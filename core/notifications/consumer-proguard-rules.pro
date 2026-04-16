# Retrofit 인터페이스 애노테이션 유지
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations

# kotlinx.serialization 모델/serializer 보존
-keep @kotlinx.serialization.Serializable class * { *; }
-keepclassmembers class **$$serializer { *; }

# AssistedInject 생성자 보존
-keepclasseswithmembers class * {
    @dagger.assisted.AssistedInject <init>(...);
}
