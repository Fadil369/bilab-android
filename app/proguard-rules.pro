# B.I.Lab release rules
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Model classes are plain data; keep them readable for crash reports.
-keep class com.brainsait.bilab.data.** { *; }
