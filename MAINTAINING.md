# Maintaining

This plugin exists as a temporary bridge until JetBrains adds native run-control tools to the bundled MCP Server.

Upstream request:

- https://youtrack.jetbrains.com/issue/IJPL-214387

## Release Checklist

1. Run `./gradlew check -q`.
2. Run `./gradlew buildPlugin -q`.
3. Run `./gradlew verifyPlugin -q`.
4. Install `build/distributions/mcp-run-control-<version>.zip` into IntelliJ IDEA.
5. Verify an MCP client can call `list_running_run_configurations`.
6. Start a long-running run configuration through `execute_run_configuration`.
7. Stop it with `stop_run_configuration`.
8. Publish manually for the first Marketplace upload.

After the first upload, `publishPlugin` can be used with `JETBRAINS_MARKETPLACE_TOKEN` or `-PintellijPlatformPublishingToken=...`.

## Known API Tradeoff

`verifyPlugin` currently reports two internal API usages:

- `RunContentDescriptor.getRunConfigurationName()`
- `ExecutionManager.getExecutors(RunContentDescriptor)`

Both are kept intentionally because the plugin needs to reconstruct the same session ids that the bundled MCP Server returns from `execute_run_configuration`.

## Retirement

When JetBrains ships native support for stopping run configurations through MCP, mark this plugin deprecated and point users to the built-in tool.
