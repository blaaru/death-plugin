I don't know why it doesn't work exactly right when you create a build, but this always works:

1. Save everything
2. In terminal, copy and paste: .\gradlew build -x test -x check -x spotbugsMain -x checkstyleMain
3. new build will be created in \bin.
