# LaserDeck PTT — R8 kuralları
#
# Uygulama yansıma (reflection), Gson/Moshi benzeri serileştirme ya da JNI
# kullanmıyor: JSON elle (org.json, platformun kendi kopyası) okunup yazılıyor.
# Activity, Service ve manifestte adı geçen sınıfları AGP zaten korur;
# kotlinx-coroutines kendi tüketici kurallarını getirir.

# Çökme raporlarında satır numaraları okunabilsin (mapping.txt Play'e yüklenir).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Enum'lar adlarıyla diske yazılıp geri okunabiliyor (valueOf/name);
# R8 bunları varsayılan olarak korur, açıkça yazmak niyeti belgeler.
-keepclassmembers enum com.voyagerroc.laserdeck.ptt.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
