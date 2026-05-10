# Kotlin / Android default rules
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keep public class * extends java.lang.Exception

# Firebase
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# Data Models — nunca ofuscar los campos usados por Firestore/Gson
-keep class com.cosmicdevour.thegame.core.model.** { *; }
-keep class com.cosmicdevour.thegame.backend.dto.** { *; }

# Billing
-keep class com.android.billingclient.** { *; }

