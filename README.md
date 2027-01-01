# QR codes in the terminal: a Gradle app you run from its Git repo

A small command-line app that prints a text or a URL as a QR code. It is an ordinary Gradle project: one class,
[ZXing](https://github.com/zxing/zxing) as its only dependency, and a test that scans the printed code back.

It shows how [JeKa](https://jeka.dev) lets people run a Gradle app straight from its Git repository. Gradle still does the
build, and nothing changes for those who work on the project.

## Run it without cloning

With [JeKa installed](https://jeka-dev.github.io/jeka/installation/):

```shell
jeka -r https://github.com/jeka-dev/demo-gradle-jeka -p https://jeka.dev
```

![QR code printed in a terminal](screenshot.png)

You need neither Gradle nor a JDK. The first run clones the repository, downloads the JDK if needed, and builds the app
with the Gradle wrapper. The next ones start the JAR already built.

## Install it as a command

```shell
jeka app: install repo=https://github.com/jeka-dev/demo-gradle-jeka name=qrcode

qrcode "Hello Gradle"
```

To update it: `jeka app: update name=qrcode`. To remove it: `jeka app: uninstall name=qrcode`.

## Work on it

It is a Gradle project like any other:

```shell
./gradlew build
```

After cloning, `./jeka -p "Hello Gradle"` builds and runs it too, without installing JeKa or a JDK. JeKa doesn't rebuild
a JAR that exists: delete `jeka-output` after a change.

## Do the same with your app

1. The Gradle build must produce a single JAR, runnable with `java -jar`: see the end of
   [build.gradle.kts](build.gradle.kts). The Shadow plugin works too.
2. Add this [jeka.properties](jeka.properties) next to it:

   ```properties
   jeka.version=0.12.5
   jeka.java.version=21

   jeka.classpath=dev.jeka:gradle-plugin
   jeka.program.build=gradle: wrapPackage
   ```

`gradle: wrapPackage` runs `./gradlew clean build -x test`, then copies the JAR to `jeka-output`, where JeKa runs it.

JeKa asks for a confirmation before it builds and runs an app from a repository you don't trust yet. Those of `jeka-dev`,
as this one, are trusted by default.

See [Make an Application Source-Runnable](https://jeka-dev.github.io/jeka/how-to/source-runnable/) for multi-module
projects, native executables and desktop apps.

## License

[Apache License 2.0](LICENSE)
