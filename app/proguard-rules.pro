# Reglas de ProGuard/R8 (minify está desactivado en release; ver app/build.gradle).
# Si se activa minify, conservar el modelo para que Gson pueda (de)serializarlo:
# -keep class com.espe.alertamovimiento.model.** { *; }
