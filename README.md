# JetBrains MCP Run Control

Small IntelliJ Platform plugin that extends the bundled JetBrains MCP Server with run-process control tools.

## Tools

- `list_running_run_configurations`
- `stop_run_configuration`

The intended flow is:

1. Start a run configuration through JetBrains MCP `execute_run_configuration`.
2. Use returned `sessionId`, or call `list_running_run_configurations`.
3. Stop the process through `stop_run_configuration`.

## Build

```bash
gradle buildPlugin -q
```

The plugin targets the locally installed IntelliJ IDEA:

```text
/Applications/IntelliJ IDEA.app
```

The resulting ZIP is written under:

```text
build/distributions/
```

## Install

In IntelliJ IDEA:

```text
Settings -> Plugins -> Gear -> Install Plugin from Disk...
```

Then restart the IDE.

