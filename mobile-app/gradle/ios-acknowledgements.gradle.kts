import java.io.File
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import org.gradle.api.GradleException
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.artifacts.result.ResolvedComponentResult
import org.gradle.maven.MavenModule
import org.gradle.maven.MavenPomArtifact

data class IosLibraryGroupSpec(
    val id: String,
    val title: String,
    val copyright: String,
    val licenseName: String,
    val licenseUrl: String,
    val groupMatcher: (String) -> Boolean,
)

private val IOS_LIBRARY_GROUP_SPECS = listOf(
    IosLibraryGroupSpec(
        id = "kotlin",
        title = "Kotlin / kotlinx",
        copyright = "Copyright 2010-2026 JetBrains s.r.o. and Kotlin Programming Language contributors.",
        licenseName = "Apache License, Version 2.0",
        licenseUrl = "http://www.apache.org/licenses/LICENSE-2.0",
        groupMatcher = { it == "org.jetbrains.kotlin" || it == "org.jetbrains.kotlinx" },
    ),
    IosLibraryGroupSpec(
        id = "compose-multiplatform",
        title = "Compose Multiplatform / Skiko / JetBrains AndroidX Multiplatform",
        copyright = "Copyright 2020-2026 JetBrains s.r.o. and contributors.",
        licenseName = "Apache License, Version 2.0",
        licenseUrl = "http://www.apache.org/licenses/LICENSE-2.0",
        groupMatcher = {
            it == "org.jetbrains.skiko" ||
                it.startsWith("org.jetbrains.compose.") ||
                it.startsWith("org.jetbrains.androidx.")
        },
    ),
    IosLibraryGroupSpec(
        id = "androidx",
        title = "AndroidX",
        copyright = "Copyright (C) The Android Open Source Project.",
        licenseName = "Apache License, Version 2.0",
        licenseUrl = "http://www.apache.org/licenses/LICENSE-2.0",
        groupMatcher = { it.startsWith("androidx.") },
    ),
    IosLibraryGroupSpec(
        id = "ktor",
        title = "Ktor",
        copyright = "Copyright 2014-2026 JetBrains s.r.o. and contributors.",
        licenseName = "Apache License, Version 2.0",
        licenseUrl = "http://www.apache.org/licenses/LICENSE-2.0",
        groupMatcher = { it == "io.ktor" },
    ),
    IosLibraryGroupSpec(
        id = "koin",
        title = "Koin",
        copyright = "Copyright 2017-2026 Kotzilla / Koin contributors.",
        licenseName = "Apache License, Version 2.0",
        licenseUrl = "http://www.apache.org/licenses/LICENSE-2.0",
        groupMatcher = { it == "io.insert-koin" },
    ),
    IosLibraryGroupSpec(
        id = "okio",
        title = "Okio",
        copyright = "Copyright 2013 Square, Inc.",
        licenseName = "Apache License, Version 2.0",
        licenseUrl = "http://www.apache.org/licenses/LICENSE-2.0",
        groupMatcher = { it == "com.squareup.okio" },
    ),
    IosLibraryGroupSpec(
        id = "stately",
        title = "Touchlab Stately",
        copyright = "Copyright 2018-2026 Touchlab.",
        licenseName = "Apache License, Version 2.0",
        licenseUrl = "http://www.apache.org/licenses/LICENSE-2.0",
        groupMatcher = { it == "co.touchlab" },
    ),
)

private val ALLOWED_APACHE_LICENSE_KEYWORDS = listOf(
    "apache-2.0",
    "apache license, version 2.0",
    "apache license 2.0",
    "apache software license, version 2.0",
    "licenses/license-2.0",
)

private val KMP_IOS_SUFFIX_REGEX = Regex("-(iosarm64|uikitarm64|iosArm64|iosx64|iossimulatorarm64)$")

private fun escapePlistXml(value: String): String = buildString(value.length + 16) {
    for (ch in value) {
        when (ch) {
            '&' -> append("&amp;")
            '<' -> append("&lt;")
            '>' -> append("&gt;")
            else -> append(ch)
        }
    }
}

private fun extractPomLicenses(pomFile: File): List<String> {
    if (!pomFile.isFile) return emptyList()
    val factory = DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = false
        isXIncludeAware = false
        isExpandEntityReferences = false
        setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
        setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
    }
    val doc = factory.newDocumentBuilder().parse(pomFile)
    val licenseNodes = doc.getElementsByTagName("license")
    val names = mutableListOf<String>()
    for (i in 0 until licenseNodes.length) {
        val node = licenseNodes.item(i)
        val children = node.childNodes
        for (j in 0 until children.length) {
            val child = children.item(j)
            if (child.nodeName == "name" || child.nodeName == "url") {
                val text = child.textContent?.trim().orEmpty()
                if (text.isNotEmpty()) names.add(text)
            }
        }
    }
    return names
}

private fun buildIosAcknowledgementsPlistContent(
    iosConfig: org.gradle.api.artifacts.Configuration,
    project: org.gradle.api.Project,
    pbxprojFile: File,
): String {
    // 1. SwiftPM（リモート／ローカル）や CocoaPods 依存が追加された場合はライセンス記載漏れを防ぐためエラーにする
    if (pbxprojFile.isFile) {
        val pbxprojText = pbxprojFile.readText()
        if (pbxprojText.contains("XCRemoteSwiftPackageReference") ||
            pbxprojText.contains("XCLocalSwiftPackageReference")
        ) {
            throw GradleException(
                "SwiftPM dependency detected in ${pbxprojFile.path}. " +
                    "Please update gradle/ios-acknowledgements.gradle.kts to include its license attribution."
            )
        }
    }
    val podfileLock = pbxprojFile.parentFile?.parentFile?.let { File(it, "Podfile.lock") }
    if (podfileLock != null && podfileLock.isFile) {
        throw GradleException(
            "CocoaPods dependency lockfile detected at ${podfileLock.path}. " +
                "Please update gradle/ios-acknowledgements.gradle.kts to include its license attribution."
        )
    }

    // 2. iosArm64CompileKlibraries の解決済み全コンポーネントを収集（直接＋推移依存）
    val resolvedModules = linkedMapOf<Pair<String, String>, String>()
    val componentIdsForPom = linkedSetOf<ModuleComponentIdentifier>()

    iosConfig.incoming.resolutionResult.allComponents.forEach { component: ResolvedComponentResult ->
        val id = component.id as? ModuleComponentIdentifier ?: return@forEach
        val normalizedArtifact = id.module.replace(KMP_IOS_SUFFIX_REGEX, "")
        val key = id.group to normalizedArtifact
        resolvedModules[key] = id.version
        componentIdsForPom.add(id)
    }

    if (resolvedModules.isEmpty()) {
        throw GradleException("No resolved iOS dependencies found in configuration '${iosConfig.name}'.")
    }

    // 3. 未登録の依存グループがあれば即座に失敗させ、ライセンス漏れを防止
    val unmappedGroups = resolvedModules.keys
        .map { it.first }
        .distinct()
        .filter { group -> IOS_LIBRARY_GROUP_SPECS.none { it.groupMatcher(group) } }
        .sorted()
    if (unmappedGroups.isNotEmpty()) {
        throw GradleException(
            "Unmapped iOS dependency group(s) found: $unmappedGroups. " +
                "Please verify their license and register them in mobile-app/gradle/ios-acknowledgements.gradle.kts, " +
                "then run ./mobile-app/gradlew -p mobile-app :composeApp:syncIosAcknowledgements"
        )
    }

    // 4. 各依存の POM からライセンス表記を確認（想定外のライセンス混入を検知）
    val pomQuery = project.dependencies.createArtifactResolutionQuery()
        .forComponents(componentIdsForPom)
        .withArtifacts(MavenModule::class.java, MavenPomArtifact::class.java)
        .execute()

    val unexpectedLicenses = mutableListOf<String>()
    pomQuery.resolvedComponents.forEach { comp ->
        val modId = comp.id as? ModuleComponentIdentifier ?: return@forEach
        val pomArtifacts = comp.getArtifacts(MavenPomArtifact::class.java)
        pomArtifacts.forEach { artifact ->
            if (artifact is org.gradle.api.artifacts.result.ResolvedArtifactResult) {
                val licenses = extractPomLicenses(artifact.file)
                if (licenses.isNotEmpty()) {
                    val isKnownApache = licenses.any { lic ->
                        val lower = lic.lowercase()
                        ALLOWED_APACHE_LICENSE_KEYWORDS.any { kw -> kw in lower }
                    }
                    if (!isKnownApache) {
                        unexpectedLicenses.add("${modId.group}:${modId.module}:${modId.version} -> $licenses")
                    }
                }
            }
        }
    }
    if (unexpectedLicenses.isNotEmpty()) {
        throw GradleException(
            "Unexpected non-Apache license(s) detected in iOS dependencies:\n" +
                unexpectedLicenses.sorted().joinToString("\n") +
                "\nPlease review license compliance and update gradle/ios-acknowledgements.gradle.kts."
        )
    }

    // 5. Spec グループごとのセクション生成
    data class PlistEntry(val title: String, val footerText: String)

    val entries = mutableListOf<PlistEntry>()
    entries.add(
        PlistEntry(
            title = "本アプリで使用しているオープンソースソフトウェア",
            footerText = "本アプリは以下のオープンソースソフトウェアを使用しています。\n" +
                "（本一覧は Gradle の iOS 解決済み依存グラフから自動生成されています）",
        )
    )

    IOS_LIBRARY_GROUP_SPECS.forEach { spec ->
        val matched = resolvedModules.entries
            .filter { (key, _) -> spec.groupMatcher(key.first) }
            .sortedWith(compareBy({ it.key.first }, { it.key.second }))
        if (matched.isNotEmpty()) {
            val moduleLines = matched.joinToString("\n") { (key, version) ->
                "• ${key.first}:${key.second} ($version)"
            }
            val footer = buildString {
                appendLine(spec.copyright)
                appendLine(
                    "Licensed under the ${spec.licenseName} (the \"License\"); " +
                        "you may not use this file except in compliance with the License. " +
                        "You may obtain a copy of the License at ${spec.licenseUrl}"
                )
                appendLine()
                appendLine("Included libraries:")
                append(moduleLines)
            }
            entries.add(PlistEntry(title = spec.title, footerText = footer))
        }
    }

    // 6. ネイティブ同梱ライブラリ（Skiko → Skia / sqlite-bundled → SQLite）
    val hasSkiko = resolvedModules.keys.any { it.first == "org.jetbrains.skiko" }
    if (hasSkiko) {
        entries.add(
            PlistEntry(
                title = "Skia Graphics Library",
                footerText = "Copyright (c) 2011 Google Inc. All rights reserved.\n" +
                    "Bundled via JetBrains Skiko (Compose Multiplatform for iOS).\n" +
                    "Licensed under the BSD 3-Clause License (full text below).",
            )
        )
    }

    val hasBundledSqlite = resolvedModules.keys.any {
        it.first == "androidx.sqlite" && it.second == "sqlite-bundled"
    }
    if (hasBundledSqlite) {
        entries.add(
            PlistEntry(
                title = "SQLite",
                footerText = "Bundled via androidx.sqlite:sqlite-bundled.\n" +
                    "SQLite is in the Public Domain: \"The author disclaims copyright to this source code.\"",
            )
        )
    }

    // 7. ライセンス全文（BSD 3-Clause / Apache License, Version 2.0 Section 1-9 全文）
    if (hasSkiko) {
        entries.add(
            PlistEntry(
                title = "BSD 3-Clause License (Skia Graphics Library)",
                footerText = """
                    Copyright (c) 2011 Google Inc. All rights reserved.

                    Redistribution and use in source and binary forms, with or without modification, are permitted provided that the following conditions are met:

                    * Redistributions of source code must retain the above copyright notice, this list of conditions and the following disclaimer.
                    * Redistributions in binary form must reproduce the above copyright notice, this list of conditions and the following disclaimer in the documentation and/or other materials provided with the distribution.
                    * Neither the name of Google Inc. nor the names of its contributors may be used to endorse or promote products derived from this software without specific prior written permission.

                    THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
                """.trimIndent(),
            )
        )
    }

    entries.add(
        PlistEntry(
            title = "Apache License, Version 2.0",
            footerText = """
                Apache License
                Version 2.0, January 2004
                http://www.apache.org/licenses/

                TERMS AND CONDITIONS FOR USE, REPRODUCTION, AND DISTRIBUTION

                1. Definitions.

                "License" shall mean the terms and conditions for use, reproduction, and distribution as defined by Sections 1 through 9 of this document.

                "Licensor" shall mean the copyright owner or entity authorized by the copyright owner that is granting the License.

                "Legal Entity" shall mean the union of the acting entity and all other entities that control, are controlled by, or are under common control with that entity. For the purposes of this definition, "control" means (i) the power, direct or indirect, to cause the direction or management of such entity, whether by contract or otherwise, or (ii) ownership of fifty percent (50%) or more of the outstanding shares, or (iii) beneficial ownership of such entity.

                "You" (or "Your") shall mean an individual or Legal Entity exercising permissions granted by this License.

                "Source" form shall mean the preferred form for making modifications, including but not limited to software source code, documentation source, and configuration files.

                "Object" form shall mean any form resulting from mechanical transformation or translation of a Source form, including but not limited to compiled object code, generated documentation, and conversions to other media types.

                "Work" shall mean the work of authorship, whether in Source or Object form, made available under the License, as indicated by a copyright notice that is included in or attached to the work (an example is provided in the Appendix below).

                "Derivative Works" shall mean any work, whether in Source or Object form, that is based on (or derived from) the Work and for which the editorial revisions, annotations, elaborations, or other modifications represent, as a whole, an original work of authorship. For the purposes of this License, Derivative Works shall not include works that remain separable from, or merely link (or bind by name) to the interfaces of, the Work and Derivative Works thereof.

                "Contribution" shall mean any work of authorship, including the original version of the Work and any modifications or additions to that Work or Derivative Works thereof, that is intentionally submitted to Licensor for inclusion in the Work by the copyright owner or by an individual or Legal Entity authorized to submit on behalf of the copyright owner. For the purposes of this definition, "submitted" means any form of electronic, verbal, or written communication sent to the Licensor or its representatives, including but not limited to communication on electronic mailing lists, source code control systems, and issue tracking systems that are managed by, or on behalf of, the Licensor for the purpose of discussing and improving the Work, but excluding communication that is conspicuously marked or otherwise designated in writing by the copyright owner as "Not a Contribution."

                "Contributor" shall mean Licensor and any individual or Legal Entity on behalf of whom a Contribution has been received by Licensor and subsequently incorporated within the Work.

                2. Grant of Copyright License. Subject to the terms and conditions of this License, each Contributor hereby grants to You a perpetual, worldwide, non-exclusive, no-charge, royalty-free, irrevocable copyright license to reproduce, prepare Derivative Works of, publicly display, publicly perform, sublicense, and distribute the Work and such Derivative Works in Source or Object form.

                3. Grant of Patent License. Subject to the terms and conditions of this License, each Contributor hereby grants to You a perpetual, worldwide, non-exclusive, no-charge, royalty-free, irrevocable (except as stated in this section) patent license to make, have made, use, offer to sell, sell, import, and otherwise transfer the Work, where such license applies only to those patent claims licensable by such Contributor that are necessarily infringed by their Contribution(s) alone or by combination of their Contribution(s) with the Work to which such Contribution(s) was submitted. If You institute patent litigation against any entity (including a cross-claim or counterclaim in a lawsuit) alleging that the Work or a Contribution incorporated within the Work constitutes direct or contributory patent infringement, then any patent licenses granted to You under this License for that Work shall terminate as of the date such litigation is filed.

                4. Redistribution. You may reproduce and distribute copies of the Work or Derivative Works thereof in any medium, with or without modifications, and in Source or Object form, provided that You meet the following conditions:

                (a) You must give any other recipients of the Work or Derivative Works a copy of this License; and
                (b) You must cause any modified files to carry prominent notices stating that You changed the files; and
                (c) You must retain, in the Source form of any Derivative Works that You distribute, all copyright, patent, trademark, and attribution notices from the Source form of the Work, excluding those notices that do not pertain to any part of the Derivative Works; and
                (d) If the Work includes a "NOTICE" text file as part of its distribution, then any Derivative Works that You distribute must include a readable copy of the attribution notices contained within such NOTICE file, excluding those notices that do not pertain to any part of the Derivative Works, in at least one of the following places: within a NOTICE text file distributed as part of the Derivative Works; within the Source form or documentation, if provided along with the Derivative Works; or, within a display generated by the Derivative Works, if and wherever such third-party notices normally appear. The contents of the NOTICE file are for informational purposes only and do not modify the License. You may add Your own attribution notices within Derivative Works that You distribute, alongside or as an addendum to the NOTICE text file from the Work, provided that such additional attribution notices cannot be construed as modifying the License.

                You may add Your own copyright statement to Your modifications and may provide additional or different license terms and conditions for use, reproduction, or distribution of Your modifications, or for any such Derivative Works as a whole, provided Your use, reproduction, or distribution of the Work otherwise complies with the conditions stated in this License.

                5. Submission of Contributions. Unless You explicitly state otherwise, any Contribution intentionally submitted for inclusion in the Work by You to the Licensor shall be under the terms and conditions of this License, without any additional terms or conditions. Notwithstanding the above, nothing herein shall supersede or modify the terms of any separate license agreement you may have executed with Licensor regarding such Contributions.

                6. Trademarks. This License does not grant permission to use the trade names, trademarks, service marks, or product names of the Licensor, except as required for reasonable and customary use in describing the origin of the Work and reproducing the content of the NOTICE file.

                7. Disclaimer of Warranty. Unless required by applicable law or agreed to in writing, Licensor provides the Work (and each Contributor provides its Contributions) on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied, including, without limitation, any warranties or conditions of TITLE, NON-INFRINGEMENT, MERCHANTABILITY, or FITNESS FOR A PARTICULAR PURPOSE. You are solely responsible for determining the appropriateness of using the Work and assume any risks associated with Your use of the Work.

                8. Limitation of Liability. In no event and under no legal theory, whether in tort (including negligence), contract, or otherwise, unless required by applicable law (such as deliberate and grossly negligent acts) or agreed to in writing, shall any Contributor be liable to You for damages, including any direct, indirect, special, incidental, or consequential damages of any character arising as a result of this License or out of the use or inability to use the Work (including but not limited to damages for loss of goodwill, work stoppage, computer failure or malfunction, or any and all other commercial damages or losses), even if such Contributor has been advised of the possibility of such damages.

                9. Accepting Warranty or Additional Liability. While redistributing the Work or Derivative Works thereof, You may choose to offer, and charge a fee for, acceptance of support, warranty, or additional liability obligations and/or rights consistent with this License. However, in accepting such obligations, You may act only on Your own behalf and on Your sole responsibility, and not on behalf of any other Contributor, and only if You agree to indemnify, defend, and hold each Contributor harmless for any liability incurred by, or claims asserted against, such Contributor by reason of your accepting any such warranty or additional liability.

                END OF TERMS AND CONDITIONS
            """.trimIndent(),
        )
    )

    // 8. Apple Property List (XML) を決定的に生成
    return buildString {
        appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
        appendLine("""<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">""")
        appendLine("""<plist version="1.0">""")
        appendLine("<dict>")
        appendLine("\t<key>StringsTable</key>")
        appendLine("\t<string>Acknowledgements</string>")
        appendLine("\t<key>PreferenceSpecifiers</key>")
        appendLine("\t<array>")
        entries.forEach { entry ->
            appendLine("\t\t<dict>")
            appendLine("\t\t\t<key>Type</key>")
            appendLine("\t\t\t<string>PSGroupSpecifier</string>")
            appendLine("\t\t\t<key>Title</key>")
            appendLine("\t\t\t<string>${escapePlistXml(entry.title)}</string>")
            appendLine("\t\t\t<key>FooterText</key>")
            appendLine("\t\t\t<string>${escapePlistXml(entry.footerText)}</string>")
            appendLine("\t\t</dict>")
        }
        appendLine("\t</array>")
        appendLine("</dict>")
        appendLine("</plist>")
    }
}

val acknowledgementsPlistFile = rootProject.file("iosApp/iosApp/Settings.bundle/Acknowledgements.plist")
val iosPbxprojFile = rootProject.file("iosApp/iosApp.xcodeproj/project.pbxproj")

tasks.register("syncIosAcknowledgements") {
    group = "verification"
    description = "Gradle の iOS 解決済み依存グラフから Settings.bundle/Acknowledgements.plist を最新化する"
    doLast {
        val iosConfig = configurations.getByName("iosArm64CompileKlibraries")
        val generated = buildIosAcknowledgementsPlistContent(iosConfig, project, iosPbxprojFile)
        acknowledgementsPlistFile.parentFile.mkdirs()
        acknowledgementsPlistFile.writeText(generated, Charsets.UTF_8)
        logger.lifecycle("Synced iOS Acknowledgements.plist -> ${acknowledgementsPlistFile.path}")
    }
}

tasks.register("checkIosAcknowledgements") {
    group = "verification"
    description = "Settings.bundle/Acknowledgements.plist が Gradle の iOS 解決済み依存グラフと一致するか検証する"
    doLast {
        if (!acknowledgementsPlistFile.isFile) {
            throw GradleException(
                "Missing ${acknowledgementsPlistFile.path}. " +
                    "Run: ./mobile-app/gradlew -p mobile-app :composeApp:syncIosAcknowledgements"
            )
        }
        val iosConfig = configurations.getByName("iosArm64CompileKlibraries")
        val expected = buildIosAcknowledgementsPlistContent(iosConfig, project, iosPbxprojFile)
            .replace("\r\n", "\n")
        val actual = acknowledgementsPlistFile.readText(Charsets.UTF_8)
            .replace("\r\n", "\n")
        if (actual != expected) {
            throw GradleException(
                "iOS Acknowledgements.plist is out of sync with resolved iOS dependencies!\n" +
                    "Please regenerate it by running:\n" +
                    "  ./mobile-app/gradlew -p mobile-app :composeApp:syncIosAcknowledgements"
            )
        }
        logger.lifecycle("Verified iOS Acknowledgements.plist is up to date.")
    }
}
