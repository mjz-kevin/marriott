import PackagePlugin
import Foundation

/// Build tool plugin that generates Swift code from gql_operation_signatures.json
///
/// This plugin runs during the build process and converts the JSON file containing
/// GraphQL operation signatures into a Swift enum for compile-time access.
///
/// Key features:
/// - Only regenerates when the JSON file changes (incremental builds)
/// - Generates type-safe Swift code for runtime signature lookup
/// - Integrates seamlessly with Xcode and command-line builds
@main
struct GenerateOperationSignatures: BuildToolPlugin {

    func createBuildCommands(context: PluginContext, target: Target) async throws -> [Command] {
        // Only run for source module targets
        guard target is SourceModuleTarget else {
            return []
        }

        let jsonFile = context.package.directoryURL
            .appending(path: "Resources")
            .appending(path: "gql_operation_signatures.json")

        let outputDir = context.pluginWorkDirectoryURL
        let outputFile = outputDir.appending(path: "GQLOperationSignatures.swift")

        let generatorScript = context.package.directoryURL
            .appending(path: "Plugins")
            .appending(path: "GenerateOperationSignatures")
            .appending(path: "generate-signatures")

        // Script execution only triggers when gql_operation_signatures.json changes
        return [
            .buildCommand(
                displayName: "Generating GraphQL Operation Signatures",
                executable: generatorScript,
                arguments: [
                    jsonFile.path(),
                    outputFile.path()
                ],
                inputFiles: [
                    jsonFile
                ],
                outputFiles: [
                    outputFile
                ]
            )
        ]
    }
}
