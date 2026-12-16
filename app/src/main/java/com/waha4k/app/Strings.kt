package com.waha4k.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf

val LocalLang = compositionLocalOf { "العربية" }

@Composable
fun T(key: String): String = tr(LocalLang.current, key)

fun tr(lang: String, key: String): String {
    val m = when (lang) {
        "العربية" -> AR
        "Français" -> FR
        else -> EN
    }
    return m[key] ?: EN[key] ?: key
}

private val EN = mapOf(
    "home" to "Home", "live" to "Live TV", "movies" to "Movies", "series" to "Series",
    "favorites" to "Favorites", "search" to "Search", "settings" to "Settings",
    "account" to "Account", "playlists" to "Change Playlist", "reload" to "Reload", "exit" to "Exit",
    "language" to "Language", "categories" to "Categories", "channels" to "Channels", "all" to "All",
    "loading" to "Loading…", "retry" to "Retry", "add_playlist" to "Add playlist",
    "playlist_name" to "Playlist name", "m3u_link" to "M3U link", "xtream" to "Xtream Codes",
    "server_url" to "Server URL (http://host:port)", "username" to "Username", "password" to "Password",
    "save" to "Save & connect", "delete" to "Delete", "no_playlist" to "Add a playlist to start",
    "empty" to "Nothing here yet", "epg" to "Program guide", "now" to "Now", "next" to "Next",
    "episodes" to "Episodes", "season" to "Season", "stream_format" to "Live stream format",
    "about" to "About", "search_hint" to "Search channels, movies, series", "tagline" to "Your entertainment, beautifully organized.",
    "error_title" to "Could not load", "choose_language" to "Choose language", "status" to "Status",
    "expires" to "Expires", "connections" to "Connections", "fill_all" to "Please fill all fields",
    "preview_hint" to "Tap a channel to preview, tap again for fullscreen", "favs_empty" to "No favorites yet",
    "clear_favs" to "Clear favorites", "play_error" to "Playback error", "no_epg" to "No program info",
    "version" to "Version", "type" to "Type", "server" to "Server", "name" to "Name",
    "welcome_title" to "Welcome to WHAHA4K",
    "welcome_sub" to "Sign in to enjoy a better viewing experience",
    "xtream_sub" to "Server : Port : Username : Password",
    "m3u_sub" to "Add your M3U URL",
    "or" to "or",
    "see_all" to "See all",
    "play" to "Play",
    "audio" to "Audio",
    "subtitles" to "Subtitles",
    "off" to "Off",
    "close" to "Close",
    "no_tracks" to "No tracks available",
    "channels_n" to "channels",
    "tv_hint" to "Select a channel to preview",
    "current_pl" to "Current playlist", "soon" to "Coming soon"
)

private val AR = mapOf(
    "home" to "الرئيسية", "live" to "بث مباشر", "movies" to "أفلام", "series" to "مسلسلات",
    "favorites" to "المفضلة", "search" to "بحث", "settings" to "الإعدادات",
    "account" to "الحساب", "playlists" to "تغيير القائمة", "reload" to "تحديث", "exit" to "خروج",
    "language" to "اللغة", "categories" to "الفئات", "channels" to "القنوات", "all" to "الكل",
    "loading" to "جاري التحميل…", "retry" to "إعادة المحاولة", "add_playlist" to "إضافة قائمة",
    "playlist_name" to "اسم القائمة", "m3u_link" to "رابط M3U", "xtream" to "Xtream Codes",
    "server_url" to "رابط السيرفر (http://host:port)", "username" to "اسم المستخدم", "password" to "كلمة المرور",
    "save" to "حفظ واتصال", "delete" to "حذف", "no_playlist" to "أضف قائمة للبدء",
    "empty" to "لا يوجد شيء هنا", "epg" to "دليل البرامج", "now" to "الآن", "next" to "التالي",
    "episodes" to "الحلقات", "season" to "الموسم", "stream_format" to "صيغة البث المباشر",
    "about" to "حول", "search_hint" to "ابحث عن قنوات، أفلام، مسلسلات", "tagline" to "ترفيهك، منظم بشكل جميل.",
    "error_title" to "تعذر التحميل", "choose_language" to "اختر اللغة", "status" to "الحالة",
    "expires" to "ينتهي في", "connections" to "الاتصالات", "fill_all" to "املأ كل الحقول",
    "preview_hint" to "اضغط على قناة للمعاينة، واضغط مرة أخرى لملء الشاشة", "favs_empty" to "لا توجد مفضلات",
    "clear_favs" to "مسح المفضلة", "play_error" to "خطأ في التشغيل", "no_epg" to "لا توجد معلومات برامج",
    "version" to "الإصدار", "type" to "النوع", "server" to "السيرفر", "name" to "الاسم",
    "welcome_title" to "مرحباً بكم في WHAHA4K",
    "welcome_sub" to "سجّل الدخول للاستمتاع بمشاهدة أفضل",
    "xtream_sub" to "السيرفر : المنفذ : المستخدم : كلمة المرور",
    "m3u_sub" to "أضف رابط M3U",
    "or" to "أو",
    "see_all" to "عرض الكل",
    "play" to "تشغيل",
    "audio" to "الصوت",
    "subtitles" to "الترجمة",
    "off" to "إيقاف",
    "close" to "إغلاق",
    "no_tracks" to "لا توجد مسارات",
    "channels_n" to "قناة",
    "tv_hint" to "اختر قناة للمعاينة",
    "current_pl" to "القائمة الحالية", "soon" to "قريباً"
)

private val FR = mapOf(
    "home" to "Accueil", "live" to "En direct", "movies" to "Films", "series" to "Séries",
    "favorites" to "Favoris", "search" to "Recherche", "settings" to "Paramètres",
    "account" to "Compte", "playlists" to "Changer de liste", "reload" to "Actualiser", "exit" to "Quitter",
    "language" to "Langue", "categories" to "Catégories", "channels" to "Chaînes", "all" to "Tout",
    "loading" to "Chargement…", "retry" to "Réessayer", "add_playlist" to "Ajouter une liste",
    "playlist_name" to "Nom de la liste", "m3u_link" to "Lien M3U", "xtream" to "Xtream Codes",
    "server_url" to "URL du serveur (http://host:port)", "username" to "Utilisateur", "password" to "Mot de passe",
    "save" to "Enregistrer et connecter", "delete" to "Supprimer", "no_playlist" to "Ajoutez une liste pour commencer",
    "empty" to "Rien ici pour l'instant", "epg" to "Guide des programmes", "now" to "Maintenant", "next" to "Ensuite",
    "episodes" to "Épisodes", "season" to "Saison", "stream_format" to "Format du direct",
    "about" to "À propos", "search_hint" to "Chercher chaînes, films, séries", "tagline" to "Vos divertissements, bien organisés.",
    "error_title" to "Chargement impossible", "choose_language" to "Choisir la langue", "status" to "Statut",
    "expires" to "Expire le", "connections" to "Connexions", "fill_all" to "Remplissez tous les champs",
    "preview_hint" to "Touchez une chaîne pour l'aperçu, touchez encore pour le plein écran", "favs_empty" to "Aucun favori",
    "clear_favs" to "Effacer les favoris", "play_error" to "Erreur de lecture", "no_epg" to "Pas d'infos programme",
    "version" to "Version", "type" to "Type", "server" to "Serveur", "name" to "Nom",
    "welcome_title" to "Bienvenue sur WHAHA4K",
    "welcome_sub" to "Connectez-vous pour une meilleure expérience",
    "xtream_sub" to "Serveur : Port : Utilisateur : Mot de passe",
    "m3u_sub" to "Ajoutez votre lien M3U",
    "or" to "ou",
    "see_all" to "Tout voir",
    "play" to "Lire",
    "audio" to "Audio",
    "subtitles" to "Sous-titres",
    "off" to "Désactivé",
    "close" to "Fermer",
    "no_tracks" to "Aucune piste",
    "channels_n" to "chaînes",
    "tv_hint" to "Choisissez une chaîne",
    "current_pl" to "Liste actuelle", "soon" to "Bientôt"
)

