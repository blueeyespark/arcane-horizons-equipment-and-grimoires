"""Build the primary Forge target after all shared-output compatibility runs finish."""
from pathlib import Path
import os,subprocess
ROOT=Path(__file__).resolve().parents[1]
gradle=next((Path.home()/'.gradle/wrapper/dists/gradle-8.8-bin').glob('*/gradle-8.8/bin/gradle.bat'))
java=next((Path.home()/'.gradle/jdks').glob('*/jdk-17*/bin/java.exe'))
with (ROOT/'build/verification-5.6.203-primary-package.log').open('w',encoding='utf-8') as log:
    result=subprocess.run([str(gradle),'build','reobfJar'],cwd=ROOT,
            env=dict(os.environ,JAVA_HOME=str(java.parent.parent)),stdout=log,stderr=subprocess.STDOUT)
print('Primary package Gradle exit:',result.returncode)
raise SystemExit(result.returncode)
