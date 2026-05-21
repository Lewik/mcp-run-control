# MCP Run Control

[![JetBrains Marketplace](https://img.shields.io/badge/JetBrains%20Marketplace-31901-000000?logo=jetbrains)](https://plugins.jetbrains.com/plugin/31901-mcp-run-control)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/31901.svg)](https://plugins.jetbrains.com/plugin/31901-mcp-run-control)
[![Build](https://github.com/Lewik/mcp-run-control/actions/workflows/build.yml/badge.svg)](https://github.com/Lewik/mcp-run-control/actions/workflows/build.yml)
[![License](https://img.shields.io/github/license/Lewik/mcp-run-control.svg)](LICENSE)
[![YouTrack](https://img.shields.io/badge/YouTrack-IJPL--214387-000000?logo=jetbrains)](https://youtrack.jetbrains.com/issue/IJPL-214387)

Small IntelliJ Platform plugin that extends the bundled MCP Server with run-process control tools.

This is a temporary workaround for [IJPL-214387](https://youtrack.jetbrains.com/issue/IJPL-214387). Once JetBrains ships native MCP run-control support, this plugin should be considered obsolete.

## Tools

- `list_running_run_configurations`
- `stop_run_configuration`

The intended flow is:

1. Start a run configuration manually in the IDE or through JetBrains MCP `execute_run_configuration`.
2. Call `list_running_run_configurations`.
3. Use the returned `sessionId` with `stop_run_configuration`.

`stop_run_configuration` accepts:

- `sessionId`: preferred exact session id returned by `execute_run_configuration` or `list_running_run_configurations`.
- `configurationName`: exact run configuration name or run content display name.
- `stopAllMatches`: false by default; ambiguous matches are rejected unless this is true.

## Build

```bash
./gradlew buildPlugin -q
```

By default, the build uses the locally installed IntelliJ IDEA if available:

```text
/Applications/IntelliJ IDEA.app
```

If it is not available, Gradle downloads IntelliJ IDEA Ultimate `2026.1.2`.

The resulting ZIP is written under:

```text
build/distributions/
```

## Verify

```bash
./gradlew check -q
./gradlew verifyPlugin -q
```

## Install

In IntelliJ IDEA:

```text
Settings -> Plugins -> Gear -> Install Plugin from Disk...
```

Then restart the IDE.

## Status

This plugin intentionally uses a small amount of non-public IntelliJ Platform API to match the bundled MCP Server session ids and stop running processes. Keeping the tool working is the priority until native support lands upstream.
