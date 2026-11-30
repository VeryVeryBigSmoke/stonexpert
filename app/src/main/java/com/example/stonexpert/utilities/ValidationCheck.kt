package com.example.stonexpert.utilities
import android.util.Patterns

fun validateEmail(email: String): RegisterValidation{
    if(email.isEmpty())
        return RegisterValidation.Failed("E-posta Kısmı Boş Olamaz.")
    if(!Patterns.EMAIL_ADDRESS.matcher(email).matches())
        return RegisterValidation.Failed("Geçersiz E-posta Adresi.")
    return RegisterValidation.Success
}

fun validatePassword(password: String): RegisterValidation{
    if(password.isEmpty())
        return RegisterValidation.Failed("Şifre Boş Olamaz.")
    if(password.length < 6)
        return RegisterValidation.Failed("Şifre En Az 6 Karakter Olmalıdır.")
    return RegisterValidation.Success
}

fun translateFirebaseError(errorMessage: String?): String {
    if (errorMessage.isNullOrBlank()) return "Bir hata oluştu. Lütfen tekrar deneyin."
    val msg = errorMessage.lowercase()
    return when {
        msg.contains("credentials") || msg.contains("invalid_login_credentials") || msg.contains("invalid-credential") -> {
            "E-posta adresi veya şifre hatalı."
        }
        msg.contains("user-not-found") || msg.contains("no user record") -> {
            "Bu e-posta adresiyle kayıtlı kullanıcı bulunamadı."
        }
        msg.contains("wrong-password") || msg.contains("password is invalid") -> {
            "Girdiğiniz şifre hatalı."
        }
        msg.contains("invalid-email") || msg.contains("badly formatted") -> {
            "Geçersiz e-posta adresi formatı."
        }
        msg.contains("user-disabled") || msg.contains("user has been disabled") -> {
            "Bu kullanıcı hesabı dondurulmuş veya engellenmiş."
        }
        msg.contains("network") || msg.contains("timeout") -> {
            "İnternet bağlantısı hatası. Lütfen bağlantınızı kontrol edin."
        }
        msg.contains("too many") || msg.contains("blocked") -> {
            "Çok fazla başarısız deneme yapıldı. Lütfen daha sonra tekrar deneyin."
        }
        else -> "E-posta adresi veya şifre hatalı."
    }
}
