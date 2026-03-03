ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "2.13.12"

lazy val root = (project in file("."))
  .settings(
    name := "CS441_LLM"
  )

assemblyOption in assembly := (assemblyOption in assembly).value.copy(includeScala = true)
resolvers += "Maven Central" at "https://repo1.maven.org/maven2"
javaOptions += "-Djava.library.path=/usr/local/lib:/usr/lib:/usr/java/packages/lib/amd64"


libraryDependencies ++= Seq(
  "org.apache.hadoop" % "hadoop-common" % "3.4.0",
  "org.apache.hadoop" % "hadoop-mapreduce-client-core" % "3.4.0",
  "org.tensorflow" % "tensorflow" % "1.15.0",
  "ch.qos.logback" % "logback-classic" % "1.5.6", // For Logback
  "org.slf4j" % "slf4j-api" % "2.0.12", // For SLF4J
  "com.typesafe" % "config" % "1.4.3", // For Typesafe Config
  "com.knuddels" % "jtokkit" % "1.1.0",
  "org.apache.hadoop" % "hadoop-mapreduce-client-jobclient" % "3.4.0" % Test,
  "org.apache.mrunit" % "mrunit" % "1.1.0" % Test,
  "org.scalatest" %% "scalatest" % "3.2.15" % Test,
  "org.mockito" %% "mockito-scala" % "1.17.12" % Test,
  "org.apache.hadoop" % "hadoop-common" % "3.2.2" % Test,
  "org.apache.hadoop" % "hadoop-mapreduce-client-core" % "3.2.2" % Test,
  "cglib" % "cglib-nodep" % "3.3.0" % Test,
  "ch.qos.logback" % "logback-classic" % "1.2.10" % Test,
  "org.nd4j" % "nd4j-api" % "1.0.0-M2.1",// Core ND4j library
  "org.nd4j" % "nd4j-native" % "1.0.0-M2.1",
  "org.nd4j" % "nd4j-native" % "1.0.0-M2.1" classifier "macosx-arm64",   // ND4j CPU Backend
  "org.nd4j" % "nd4j-native-platform" % "1.0.0-M2.1", // ND4j CPU Backend with platform support
  "org.bytedeco" % "openblas" % "0.3.21-1.5.8" classifier "macosx-arm64"
)


assembly / assemblyMergeStrategy := {
  // Discard various LICENSE and META-INF files
  case PathList("META-INF", "LICENSE") => MergeStrategy.discard
  case PathList("META-INF", "License") => MergeStrategy.discard
  case PathList("META-INF", "LICENSE.txt") => MergeStrategy.discard
  case PathList("META-INF", "LICENSE.TXT") => MergeStrategy.discard
  case PathList("META-INF", "license.txt") => MergeStrategy.discard
  case PathList("module-info.class") => MergeStrategy.discard

  // Handle specific files
  case PathList("META-INF", "io.netty.versions.properties") => MergeStrategy.first
  case PathList("reference.conf") => MergeStrategy.concat

  // Handle services and MANIFEST files within META-INF
  case PathList("META-INF", xs @ _*) =>
    xs match {
      case "MANIFEST.MF" :: Nil => MergeStrategy.discard
      case "services" :: _ => MergeStrategy.concat
      case _ => MergeStrategy.discard
    }

  // Handle specific packages and file extensions
  case PathList("META-INF", "services", xs @ _*) => MergeStrategy.concat
  case PathList("javax", "xml", xs @ _*) => MergeStrategy.first
  case PathList("com", "fasterxml", xs @ _*) => MergeStrategy.first

  // Handle files based on their extensions
  case PathList(ps @ _*) if ps.last endsWith ".class" => MergeStrategy.first
  case PathList(ps @ _*) if ps.last endsWith ".html" => MergeStrategy.rename
  case x if x.endsWith(".proto") => MergeStrategy.rename

  // Discard files containing "hadoop"
  case x if x.contains("hadoop") => MergeStrategy.discard

  // Default to keeping the first occurrence
  case _ => MergeStrategy.first
}