# KInjector

## Use case

A kernel-assisted shared-library [injector](https://github.com/aimardcr/KInjector) for Android. Loads any `.so` into a target process without `ptrace`, in-process `dlopen` or visible traces in `/proc/<pid>/maps`. 

## Explanation

Inject frida [gadget](https://frida.re/docs/gadget/) (or any other `.so` files) stealthy into a process. Might be useful to avoid certain detections (e.g. `ptrace`).

## Usage

```
$ wget https://github.com/frida/frida/releases/download/17.32.0/frida-gadget-17.32.0-android-arm64.so.xz
$ xz -d frida-gadget-17.32.0-android-arm64.so.xz
$ adb push frida-gadget-17.32.0-android-arm64.so /data/local/tmp/
$ ./scripts/run.sh -p $(adb shell pidof com.example.test) -s /data/local/tmp/frida-gadget-17.32.0-android-arm64.so --register-to-solist
```

```
$ adb logcat -s Frida 
--------- beginning of main
12-05 15:28:46.768  6777  6936 I Frida   : Listening on 127.0.0.1 TCP port 27042
```

```
$ adb forward tcp:27042 tcp:27042   
27042
$ frida-ps -H 127.0.0.1:27042       
 PID  Name
----  ------
6777  Gadget
$ frida -H 127.0.0.1:27042 Gadget 
     ____
    / _  |   Frida 17.28.1 - A world-class dynamic instrumentation toolkit
   | (_| |
    > _  |   Commands:
   /_/ |_|       help      -> Displays the help system
   . . . .       object?   -> Display information about 'object'
   . . . .       exit/quit -> Exit
   . . . .
   . . . .   Prefer a GUI? Luma is the official Frida app, with a live REPL,
   . . . .   persistent sessions & collaboration. https://luma.frida.re/
   . . . .
   . . . .   Connected to 127.0.0.1:27042 (id=socket@127.0.0.1:27042)
                                                                                
[Remote::Gadget ]-> exit

Thank you for using Frida!
```

References:
- <https://github.com/aimardcr/KInjector/pull/2>
