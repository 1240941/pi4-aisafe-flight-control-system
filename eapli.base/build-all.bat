@echo OFF
echo make sure JAVA_HOME is set to JDK folder
echo make sure maven is on the system PATH
mvn -B %1 package dependency:copy-dependencies -Dmaven.javadoc.skip=true