# r2frida

## Use case

[radare2](./radare2.md) plugin that ships [frida](./frida.md) and allows to instrument local or remote processes using r2 commands (but supports frida scripts as well).

## Explanation

Hook certain Java or native functions to:

- trace calls and print callstacks
- inspect or modify their arguments or return values
- change their implementation completely

## Usage

Note: install both [radare2](./prerequisites.md#radare2) and [r2frida](./prerequisites.md#r2frida) first.

Get backtrace:

```
$ r2 frida://attach/usb//$(adb shell pidof com.example.test)
 -- Enable asm.trace to see the tracing information inside the disassembly
[0x5e03fca000]> :dt _Z8do_probev
[0x5e03fca000]> [dt][Wed Dec 02 2026 12:25:38 GMT+0100] 0x6e488ab88c - args: [] backtrace: 0x6e488ab90c libnative-lib.so!Java_com_example_test_Test_probe+0x18,0x6e4dfc8274 libart.so!art_quick_generic_jni_trampoline+0x94,0x6e4dfb0fc4 libart.so!art_quick_invoke_static_stub+0x284,0x6e4e3e4f54 libart.so!_ZN3art11interpreter6DoCallILb0EEEbPNS_9ArtMethodEPNS_6ThreadERNS_11ShadowFrameEPKNS_11InstructionEtbPNS_6JValueE+0x9b8,0x6e4e1bcc3c libart.so!_ZN3art11interpreter20ExecuteSwitchImplCppILb0EEEvPNS0_17SwitchImplContextE+0x2b0,0x6e4e1cd43c libart.so!ExecuteSwitchImplAsm+0xc,0x6e4e3e4f10 libart.so!_ZN3art11interpreter6DoCallILb0EEEbPNS_9ArtMethodEPNS_6ThreadERNS_11ShadowFrameEPKNS_11InstructionEtbPNS_6JValueE+0x974,0x6e4e1bcc3c libart.so!_ZN3art11interpreter20ExecuteSwitchImplCppILb0EEEvPNS0_17SwitchImplContextE+0x2b0,0x6e4e1cd43c libart.so!ExecuteSwitchImplAsm+0xc,0x6e4e3e4f10 libart.so!_ZN3art11interpreter6DoCallILb0EEEbPNS_9ArtMethodEPNS_6ThreadERNS_11ShadowFrameEPKNS_11InstructionEtbPNS_6JValueE+0x974,0x6e4e1bcc3c libart.so!_ZN3art11interpreter20ExecuteSwitchImplCppILb0EEEvPNS0_17SwitchImplContextE+0x2b0,0x6e4e1cd43c libart.so!ExecuteSwitchImplAsm+0xc,0x6e4e1cc848 libart.so!artQuickToInterpreterBridge+0x4c4,0x6e4dfc83ac libart.so!art_quick_to_interpreter_bridge+0x5c,0x484d7374,0x484d7374
[0x5e03fca000]>
```

List class members:

```
$ r2 frida://attach/usb//com.example.test
 -- Search for strings in memory: ':/ "secret"' or hex: ':/x deadbeef'
[0x57e8052000]> :ic com.example.plugin.Hidden
private static int com.example.plugin.Hidden.check(int)
private native java.lang.String com.example.plugin.Hidden.decode(java.lang.String)
private static native boolean com.example.plugin.Hidden.isDebugged()
public java.lang.String com.example.plugin.Hidden.secret()
private static int com.example.plugin.Hidden.instances
private java.lang.String com.example.plugin.Hidden.key
public java.lang.String com.example.plugin.Hidden.name
public com.example.plugin.Hidden()
[0x57e8052000]> ^D
```

Search instances of a given type:

```
$ r2 -q -c ':/i java.lang.Thread' frida://attach/usb//6960
0x4132 android.os.HandlerThread
0x40ca java.util.prefs.FileSystemPreferences$3
0x402e java.lang.Thread
0x3d56 java.util.logging.LogManager$Cleaner
0x3d32 java.lang.Thread
0x3cba java.lang.Thread
0x3c6e android.os.HandlerThread
0x3c3a java.lang.Thread
...
```
