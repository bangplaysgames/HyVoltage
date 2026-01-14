# TestMod - HyVoltage Dependency Test

## Purpose

This is a test mod that demonstrates how to use HyVoltage as a dependency. It verifies that:

1. HyVoltage initializes before dependent mods
2. The API is accessible during setup
3. Components can be registered successfully
4. Events can be subscribed to

## What It Does

### Setup Phase
- Verifies HyVoltage is initialized
- Gets the component registry
- Gets the event registry
- Subscribes to network formation events
- Registers a test generator and machine

### Start Phase
- Logs successful startup

### Runtime
- Listens for network formation events and logs them

## Testing

To test HyVoltage with this dependent mod:

1. Build HyVoltage:
   ```bash
   ./gradlew.bat build
   ```

2. Build the test mod:
   ```bash
   ./gradlew.bat :test-mod:build
   ```

3. Run the server:
   ```bash
   ./gradlew.bat runServer
   ```

4. Expected output:
   - HyVoltage should setup first
   - TestMod should setup second
   - TestMod should successfully access all HyVoltage APIs
   - Both plugins should start successfully
   - No shutdown errors

## Success Criteria

✓ HyVoltage setup completes before TestMod setup
✓ TestMod can access HyVoltage.getComponentRegistry()
✓ TestMod can access HyVoltage.getHVEventRegistry()
✓ TestMod successfully registers components
✓ TestMod successfully subscribes to events
✓ Both plugins remain running (no premature shutdown)
