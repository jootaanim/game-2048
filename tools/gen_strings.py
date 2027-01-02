#!/usr/bin/env python3
"""초간단 2048 — 10개 언어 문자열 리소스 생성기.

기본(values/strings.xml)은 영어(en). 지원 로케일:
ko, ja, zh-TW, es, pt-BR, de, fr, id(in), vi
공통 UI 문구(테마·언어·문의하기 등)는 tools/common_i18n.json 의 번역을 그대로 쓴다.
"""
import json
import os
import re

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")
COMMON = os.path.join(ROOT, "tools", "common_i18n.json")

LOCALES = ["en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi"]
DIRS = {
    "en": "values",
    "ko": "values-ko",
    "ja": "values-ja",
    "zh-TW": "values-zh-rTW",
    "es": "values-es",
    "pt-BR": "values-pt-rBR",
    "de": "values-de",
    "fr": "values-fr",
    "id": "values-in",
    "vi": "values-vi",
}

BANNED = ["\ud1a0\uc2a4", "to" + "ss", "\ud53c\ud06c", "pic" + "kle"]

S = []


def add(key, en, ko, ja, zh, es, pt, de, fr, idn, vi):
    S.append((key, {
        "en": en, "ko": ko, "ja": ja, "zh-TW": zh, "es": es,
        "pt-BR": pt, "de": de, "fr": fr, "id": idn, "vi": vi,
    }))


def add_common(key):
    with open(COMMON, encoding="utf-8") as f:
        data = json.load(f)
    d = {loc: data[loc][key].replace("\\'", "'").replace('\\"', '"') for loc in LOCALES}
    S.append((key, d))


# ── 앱 · 탭 ────────────────────────────────────────────────
add("app_name",
    "Simple 2048", "초간단 2048", "シンプル 2048", "簡易 2048", "2048 Simple",
    "2048 Simples", "Einfaches 2048", "2048 Simple", "2048 Sederhana", "2048 Đơn Giản")
add("tab_game", "Game", "게임", "ゲーム", "遊戲", "Juego", "Jogo", "Spiel", "Jeu", "Permainan", "Trò chơi")
add("tab_records", "Records", "기록", "記録", "紀錄", "Récords", "Recordes", "Rekorde", "Records", "Rekor", "Kỷ lục")
add("tab_settings", "Settings", "설정", "設定", "設定", "Ajustes", "Configurações", "Einstellungen", "Paramètres", "Pengaturan", "Cài đặt")

# ── 게임 화면 ──────────────────────────────────────────────
add("game_subtitle",
    "Swipe or use the arrow keys to slide the tiles",
    "스와이프하거나 방향키로 타일을 옮겨요",
    "スワイプまたは矢印キーでタイルを動かします",
    "滑動或使用方向鍵移動方塊",
    "Desliza o usa las flechas para mover las fichas",
    "Deslize ou use as setas para mover as peças",
    "Wische oder nutze die Pfeiltasten, um die Kacheln zu verschieben",
    "Glissez ou utilisez les flèches pour déplacer les tuiles",
    "Geser atau pakai tombol panah untuk menggeser angka",
    "Vuốt hoặc dùng phím mũi tên để di chuyển ô số")
add("game_goal",
    "Merge the same numbers to reach 2048",
    "같은 숫자를 합쳐 2048을 만들어 보세요",
    "同じ数字を合わせて 2048 を目指しましょう",
    "合併相同數字，拼出 2048",
    "Combina números iguales para llegar a 2048",
    "Junte números iguais para chegar a 2048",
    "Kombiniere gleiche Zahlen bis 2048",
    "Fusionnez les mêmes nombres pour atteindre 2048",
    "Gabungkan angka yang sama untuk mencapai 2048",
    "Ghép các số giống nhau để đạt 2048")
add("score_label", "Score", "점수", "スコア", "分數", "Puntos", "Pontos", "Punkte", "Score", "Skor", "Điểm")
add("best_label", "Best", "최고", "ベスト", "最高", "Mejor", "Melhor", "Best", "Meilleur", "Terbaik", "Kỷ lục")
add("btn_undo", "Undo", "되돌리기", "元に戻す", "復原", "Deshacer", "Desfazer", "Rückgängig", "Annuler", "Urungkan", "Hoàn tác")
add("undo_with_count",
    "Undo %1$d", "되돌리기 %1$d", "元に戻す %1$d", "復原 %1$d", "Deshacer %1$d",
    "Desfazer %1$d", "Rückgängig %1$d", "Annuler %1$d", "Urungkan %1$d", "Hoàn tác %1$d")
add("btn_new_game", "New game", "새 게임", "新しいゲーム", "新遊戲", "Nueva partida",
    "Novo jogo", "Neues Spiel", "Nouvelle partie", "Permainan baru", "Ván mới")
add("undo_empty",
    "Nothing to undo yet",
    "되돌릴 수 있는 동작이 없어요",
    "まだ元に戻せる操作がありません",
    "還沒有可以復原的步驟",
    "Aún no hay nada que deshacer",
    "Ainda não há nada para desfazer",
    "Noch nichts zum Rückgängigmachen",
    "Rien à annuler pour l’instant",
    "Belum ada yang bisa diurungkan",
    "Chưa có gì để hoàn tác")
add("undo_done",
    "Undid one move",
    "한 수 되돌렸어요",
    "一手戻しました",
    "已復原一步",
    "Se deshizo un movimiento",
    "Uma jogada desfeita",
    "Ein Zug rückgängig gemacht",
    "Un coup annulé",
    "Satu langkah diurungkan",
    "Đã hoàn tác một nước")
add("dialog_new_game_title", "New game", "새 게임", "新しいゲーム", "新遊戲", "Nueva partida",
    "Novo jogo", "Neues Spiel", "Nouvelle partie", "Permainan baru", "Ván mới")
add("dialog_new_game_msg",
    "End this game (%1$d points) and start a new one?",
    "지금 게임(%1$d점)을 끝내고 새 게임을 시작할까요?",
    "現在のゲーム（%1$d点）を終えて新しいゲームを始めますか？",
    "要結束目前的遊戲（%1$d 分）並開始新遊戲嗎？",
    "¿Terminar esta partida (%1$d puntos) y empezar una nueva?",
    "Encerrar este jogo (%1$d pontos) e começar um novo?",
    "Dieses Spiel (%1$d Punkte) beenden und ein neues starten?",
    "Terminer cette partie (%1$d points) et en commencer une nouvelle ?",
    "Akhiri permainan ini (%1$d poin) dan mulai yang baru?",
    "Kết thúc ván này (%1$d điểm) và bắt đầu ván mới?")
add("btn_start", "Start", "시작", "スタート", "開始", "Empezar", "Começar", "Starten", "Commencer", "Mulai", "Bắt đầu")
add("btn_reset", "Reset", "초기화", "リセット", "重設", "Restablecer", "Redefinir", "Zurücksetzen", "Réinitialiser", "Reset", "Đặt lại")
add("win_title",
    "You made 2048!",
    "2048 달성!",
    "2048 達成！",
    "達成 2048！",
    "¡Lograste 2048!",
    "Você fez 2048!",
    "2048 geschafft!",
    "2048 atteint !",
    "2048 tercapai!",
    "Đạt 2048!")
add("win_msg",
    "Congratulations! Keep playing for even higher tiles. Score %1$d",
    "축하해요! 계속 이어서 더 높은 타일에 도전해 보세요. 점수 %1$d",
    "おめでとうございます！このまま続けてさらに高いタイルを目指しましょう。スコア %1$d",
    "恭喜！繼續挑戰更高的數字吧。分數 %1$d",
    "¡Felicidades! Sigue jugando para lograr fichas aún más altas. Puntos: %1$d",
    "Parabéns! Continue jogando para alcançar peças ainda maiores. Pontos: %1$d",
    "Glückwunsch! Spiel weiter für noch höhere Kacheln. Punkte: %1$d",
    "Félicitations ! Continuez pour atteindre des tuiles encore plus grandes. Score : %1$d",
    "Selamat! Lanjutkan untuk angka yang lebih tinggi. Skor %1$d",
    "Chúc mừng! Hãy tiếp tục để đạt những ô số cao hơn. Điểm %1$d")
add("btn_continue", "Keep going", "계속하기", "続ける", "繼續", "Continuar", "Continuar",
    "Weiterspielen", "Continuer", "Lanjutkan", "Tiếp tục")
add("gameover_title", "Game over", "게임 오버", "ゲームオーバー", "遊戲結束", "Fin del juego",
    "Fim de jogo", "Spiel vorbei", "Partie terminée", "Permainan selesai", "Hết lượt")
add("gameover_msg",
    "Score %1$d · Start a new game and try again",
    "점수 %1$d · 새 게임으로 다시 도전해 보세요",
    "スコア %1$d · 新しいゲームでもう一度挑戦しましょう",
    "分數 %1$d · 開始新遊戲再挑戰一次",
    "Puntos: %1$d · Empieza una nueva partida",
    "Pontos: %1$d · Comece um novo jogo para tentar de novo",
    "Punkte: %1$d · Starte ein neues Spiel",
    "Score : %1$d · Lancez une nouvelle partie",
    "Skor %1$d · Mulai permainan baru dan coba lagi",
    "Điểm %1$d · Bắt đầu ván mới để thử lại")

# ── 기록 화면 ──────────────────────────────────────────────
add("records_subtitle",
    "Best score and plays for each board size",
    "보드 크기별 최고 기록과 플레이 횟수",
    "ボードサイズごとの最高記録とプレイ回数",
    "各盤面大小的最高紀錄與遊玩次數",
    "Mejor puntuación y partidas por tamaño de tablero",
    "Melhor pontuação e partidas por tamanho do tabuleiro",
    "Bestwert und Partien für jede Feldgröße",
    "Meilleur score et parties par taille de grille",
    "Skor terbaik dan jumlah main per ukuran papan",
    "Điểm cao nhất và số lần chơi theo kích thước bàn")
add("stat_best_score", "Best score", "최고 점수", "ベストスコア", "最高分數", "Mejor puntuación",
    "Melhor pontuação", "Bestpunktzahl", "Meilleur score", "Skor terbaik", "Điểm cao nhất")
add("stat_best_tile", "Best tile", "최고 타일", "最高タイル", "最高方塊", "Mejor ficha",
    "Melhor peça", "Beste Kachel", "Meilleure tuile", "Angka tertinggi", "Ô số cao nhất")
add("stat_play_count", "Games played", "플레이 횟수", "プレイ回数", "遊玩次數", "Partidas jugadas",
    "Partidas jogadas", "Gespielte Partien", "Parties jouées", "Jumlah bermain", "Số lần chơi")
add("stat_clear_count", "2048 clears", "2048 클리어", "2048 クリア", "2048 達成次數", "Veces 2048",
    "Vezes 2048", "2048 geschafft", "2048 atteints", "Capai 2048", "Lần đạt 2048")
add("current_chip", "Current", "현재", "現在", "目前", "Actual", "Atual", "Aktuell", "Actuel", "Saat ini", "Hiện tại")
add("btn_clear_records", "Clear records", "기록 초기화", "記録をリセット", "重設紀錄", "Borrar récords",
    "Limpar recordes", "Rekorde löschen", "Effacer les records", "Hapus rekor", "Xóa kỷ lục")
add("dialog_clear_records_title", "Clear records?", "기록 초기화", "記録をリセットしますか？", "要重設紀錄嗎？",
    "¿Borrar récords?", "Limpar recordes?", "Rekorde löschen?", "Effacer les records ?", "Hapus rekor?", "Xóa kỷ lục?")
add("dialog_clear_records_msg",
    "All records and games in progress will be deleted. This can’t be undone.",
    "모든 보드 크기의 기록과 진행 중인 게임이 삭제돼요. 되돌릴 수 없어요.",
    "すべてのサイズの記録と進行中のゲームが削除されます。元に戻せません。",
    "所有盤面大小的紀錄與進行中的遊戲都會被刪除，無法復原。",
    "Se borrarán todos los récords y partidas en curso. No se puede deshacer.",
    "Todos os recordes e jogos em andamento serão apagados. Não dá para desfazer.",
    "Alle Rekorde und laufenden Spiele werden gelöscht. Das lässt sich nicht rückgängig machen.",
    "Tous les records et les parties en cours seront supprimés. Action irréversible.",
    "Semua rekor dan permainan yang sedang berjalan akan dihapus. Tidak bisa dibatalkan.",
    "Toàn bộ kỷ lục và ván đang chơi sẽ bị xóa. Không thể hoàn tác.")
add("toast_records_cleared", "Records cleared", "기록을 초기화했어요", "記録をリセットしました", "已重設紀錄",
    "Récords borrados", "Recordes limpos", "Rekorde gelöscht", "Records effacés", "Rekor dihapus", "Đã xóa kỷ lục")
add("records_footnote",
    "Records are saved only on this device.",
    "기록은 이 기기에만 저장돼요.",
    "記録はこの端末にのみ保存されます。",
    "紀錄只會儲存在這台裝置上。",
    "Los récords se guardan solo en este dispositivo.",
    "Os recordes ficam salvos só neste aparelho.",
    "Rekorde werden nur auf diesem Gerät gespeichert.",
    "Les records sont enregistrés uniquement sur cet appareil.",
    "Rekor hanya disimpan di perangkat ini.",
    "Kỷ lục chỉ được lưu trên thiết bị này.")

# ── 설정 화면 ──────────────────────────────────────────────
add("settings_subtitle",
    "Theme, board size, vibration, sound and language",
    "테마·보드 크기·진동·소리·언어",
    "テーマ・ボードサイズ・振動・サウンド・言語",
    "主題、盤面大小、震動、音效與語言",
    "Tema, tablero, vibración, sonido e idioma",
    "Tema, tabuleiro, vibração, som e idioma",
    "Design, Feldgröße, Vibration, Ton und Sprache",
    "Thème, grille, vibration, son et langue",
    "Tema, ukuran papan, getaran, suara, dan bahasa",
    "Giao diện, bàn chơi, rung, âm thanh và ngôn ngữ")
add("section_board", "Board size", "보드 크기", "ボードサイズ", "盤面大小", "Tamaño del tablero",
    "Tamanho do tabuleiro", "Spielfeldgröße", "Taille de la grille", "Ukuran papan", "Kích thước bàn")
add("board_size_format", "%1$d × %2$d", "%1$d × %2$d", "%1$d × %2$d", "%1$d × %2$d", "%1$d × %2$d",
    "%1$d × %2$d", "%1$d × %2$d", "%1$d × %2$d", "%1$d × %2$d", "%1$d × %2$d")
add("board_hint",
    "Each board size keeps its own game in progress.",
    "보드 크기마다 진행 중인 게임을 따로 이어서 할 수 있어요.",
    "サイズごとに進行中のゲームを別々に続けられます。",
    "每種盤面大小會分別保存進行中的遊戲。",
    "Cada tamaño guarda su propia partida en curso.",
    "Cada tamanho guarda seu próprio jogo em andamento.",
    "Jede Größe speichert ihr eigenes laufendes Spiel.",
    "Chaque taille conserve sa propre partie en cours.",
    "Setiap ukuran menyimpan permainannya sendiri.",
    "Mỗi kích thước lưu riêng ván đang chơi.")
add("board_changed_format",
    "Board size changed to %1$d × %2$d",
    "보드 크기를 %1$d × %2$d로 바꿨어요",
    "ボードサイズを %1$d × %2$d に変更しました",
    "已將盤面大小改為 %1$d × %2$d",
    "Tamaño del tablero cambiado a %1$d × %2$d",
    "Tamanho do tabuleiro alterado para %1$d × %2$d",
    "Spielfeldgröße auf %1$d × %2$d geändert",
    "Taille de la grille passée à %1$d × %2$d",
    "Ukuran papan diubah ke %1$d × %2$d",
    "Đã đổi kích thước bàn sang %1$d × %2$d")
add("section_game", "Game", "게임", "ゲーム", "遊戲", "Juego", "Jogo", "Spiel", "Jeu", "Permainan", "Trò chơi")
add("vibration_label", "Vibration", "진동", "振動", "震動", "Vibración", "Vibração", "Vibration", "Vibration", "Getaran", "Rung")
add("vibration_sub",
    "A short buzz when tiles merge",
    "타일이 합쳐질 때 짧게 진동해요",
    "タイルが合わさると短く振動します",
    "方塊合併時會短暫震動",
    "Una vibración corta al combinar fichas",
    "Uma vibração curta ao juntar peças",
    "Kurz vibrieren, wenn Kacheln verschmelzen",
    "Une courte vibration quand les tuiles fusionnent",
    "Getar singkat saat angka bergabung",
    "Rung ngắn khi các ô số ghép lại")
add("sound_label", "Sound", "소리", "サウンド", "音效", "Sonido", "Som", "Ton", "Son", "Suara", "Âm thanh")
add("sound_sub",
    "A soft tone when tiles move and merge",
    "타일이 움직이고 합쳐질 때 소리를 내요",
    "タイルが動いたり合わさったりすると音が鳴ります",
    "方塊移動與合併時會發出聲音",
    "Un tono suave al mover y combinar fichas",
    "Um som suave ao mover e juntar peças",
    "Ein leiser Ton beim Verschieben und Verschmelzen",
    "Un son doux quand les tuiles bougent et fusionnent",
    "Nada lembut saat angka bergeser dan bergabung",
    "Âm thanh nhẹ khi ô số di chuyển và ghép lại")

# ── 문의하기 · 앱 정보 ─────────────────────────────────────
add("info_title",
    "Contact & app info", "문의하기 · 앱 정보", "お問い合わせ・アプリ情報", "聯絡與應用程式資訊",
    "Contacto e información", "Contato e informações", "Kontakt & App-Info",
    "Contact et infos", "Kontak & info aplikasi", "Liên hệ & thông tin ứng dụng")
add("info_local_notice",
    "Game progress, records and settings are stored only on this device and are never sent to a server.",
    "게임 진행 상태·기록·설정은 이 기기에만 저장되며 외부 서버로 전송되지 않아요.",
    "ゲームの進行状況・記録・設定はこの端末にのみ保存され、外部サーバーには送信されません。",
    "遊戲進度、紀錄與設定只儲存在這台裝置上，不會傳送到伺服器。",
    "El progreso, los récords y los ajustes se guardan solo en este dispositivo y nunca se envían a un servidor.",
    "O progresso, os recordes e as configurações ficam salvos só neste aparelho e nunca são enviados a um servidor.",
    "Spielfortschritt, Rekorde und Einstellungen werden nur auf diesem Gerät gespeichert und nie an einen Server gesendet.",
    "La progression, les records et les réglages sont enregistrés uniquement sur cet appareil et ne sont jamais envoyés à un serveur.",
    "Progres permainan, rekor, dan pengaturan hanya disimpan di perangkat ini dan tidak pernah dikirim ke server.",
    "Tiến trình chơi, kỷ lục và cài đặt chỉ lưu trên thiết bị này và không bao giờ gửi lên máy chủ.")


# ── 공유 · 개발자의 다른 앱 보기 (Guide Rule 14 · v1.0.2) ────────────────
add("share_section_title",
    "Share & more apps", "공유 · 다른 앱", "共有・他のアプリ", "分享與更多應用程式",
    "Compartir y más apps", "Compartilhar e mais apps", "Teilen & weitere Apps",
    "Partager et autres applis", "Bagikan & aplikasi lain", "Chia sẻ & ứng dụng khác")
add("settings_share_title",
    "Share this app", "앱 공유하기", "アプリを共有", "分享應用程式",
    "Compartir la app", "Compartilhar o app", "App teilen",
    "Partager l'application", "Bagikan aplikasi", "Chia sẻ ứng dụng")
add("settings_share_sub",
    "Tell a friend about this app", "친구에게 이 앱을 소개해요", "友だちにこのアプリを紹介しましょう", "向朋友介紹這個應用程式",
    "Recomienda esta app a un amigo", "Indique este app para um amigo", "Empfiehl diese App einem Freund",
    "Faites découvrir cette appli à un ami", "Perkenalkan aplikasi ini ke teman", "Giới thiệu ứng dụng này với bạn bè")
add("settings_more_apps_title",
    "See developer's other apps", "개발자의 다른 앱 보기", "開発者の他のアプリを見る", "查看開發者的其他應用程式",
    "Ver más apps del desarrollador", "Ver outros apps do desenvolvedor", "Weitere Apps des Entwicklers ansehen",
    "Voir les autres applis du développeur", "Lihat aplikasi lain dari pengembang", "Xem ứng dụng khác của nhà phát triển")
add("settings_more_apps_sub",
    "Browse more apps by the developer", "만든 다른 앱을 둘러봐요", "開発者の他のアプリをのぞいてみましょう", "逛逛開發者的其他作品",
    "Explora otras apps del desarrollador", "Conheça outros apps do desenvolvedor", "Entdecke weitere Apps des Entwicklers",
    "Découvrez les autres applis du développeur", "Jelajahi aplikasi lain buatan pengembang", "Khám phá các ứng dụng khác của nhà phát triển")
add("share_chooser_title",
    "Share app", "앱 공유하기", "アプリを共有", "分享應用程式",
    "Compartir app", "Compartilhar app", "App teilen",
    "Partager l'application", "Bagikan aplikasi", "Chia sẻ ứng dụng")
add("share_app_desc",
    "Swipe or use the arrow keys to merge matching tiles and reach 2048.",
    "스와이프와 방향키로 같은 숫자를 합쳐 2048에 도전하는 간단한 퍼즐 게임이에요.",
    "スワイプや矢印キーで同じ数字を合わせて 2048 を目指すシンプルなパズルゲームです。",
    "滑動或使用方向鍵合併相同數字，挑戰 2048 的簡單數字拼圖遊戲。",
    "Desliza o usa las flechas para combinar números iguales y llegar a 2048.",
    "Deslize ou use as setas para juntar números iguais e chegar a 2048.",
    "Wische oder nutze die Pfeiltasten, um gleiche Zahlen zu kombinieren und 2048 zu erreichen.",
    "Glissez ou utilisez les flèches pour fusionner les mêmes nombres et atteindre 2048.",
    "Geser atau gunakan tombol panah untuk menggabungkan angka yang sama hingga 2048.",
    "Vuốt hoặc dùng phím mũi tên để ghép các số giống nhau và đạt 2048.")
add("share_app_message",
    "%1$s — %2$s\\n%3$s", "%1$s — %2$s\\n%3$s", "%1$s — %2$s\\n%3$s", "%1$s — %2$s\\n%3$s",
    "%1$s — %2$s\\n%3$s", "%1$s — %2$s\\n%3$s", "%1$s — %2$s\\n%3$s",
    "%1$s — %2$s\\n%3$s", "%1$s — %2$s\\n%3$s", "%1$s — %2$s\\n%3$s")
add("toast_share_failed",
    "No app available to share with", "공유할 앱을 찾을 수 없어요", "共有できるアプリが見つかりません",
    "找不到可分享的應用程式", "No hay ninguna app disponible para compartir",
    "Nenhum app disponível para compartilhar", "Keine App zum Teilen verfügbar",
    "Aucune appli disponible pour partager", "Tidak ada aplikasi untuk berbagi",
    "Không có ứng dụng nào để chia sẻ")

# ── 공통 문구(기존 앱 번역 재사용) ─────────────────────────
for k in [
    "btn_info_desc", "back_desc",
    "section_language", "language_label", "language_system", "dialog_language_title",
    "section_theme", "theme_system", "theme_light", "theme_dark",
    "section_about", "row_info", "row_info_sub", "row_contact", "row_contact_sub",
    "row_privacy", "row_privacy_sub", "btn_change", "btn_cancel", "btn_delete", "btn_ok",
    "info_subtitle", "info_section_contact", "info_operator", "info_email",
    "btn_send_email", "btn_copy_email", "snack_email_copied",
    "info_section_app", "info_app_version", "info_ad_notice",
    "toast_cant_open_browser", "toast_no_email_app",
]:
    add_common(k)

UNTRANSLATED = [
    ("privacy_policy_url", "https://jootaanim.github.io/game-2048/privacy-policy.html"),
    ("contact_url", "https://jootaanim.github.io/game-2048/contact.html"),
    ("play_store_url", "https://play.google.com/store/apps/details?id=com.jootaanim.game2048"),
    ("developer_apps_url", "https://jootaanim.github.io/"),
    ("admob_banner_unit_id", "ca-app-pub-4656291081553950/4299123336"),
    ("app_version_label", "v1.0.2"),
    ("info_operator_value", "psdus"),
    ("info_email_value", "psdus0331@gmail.com"),
]


def xml_escape(s):
    return (s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace("'", "\\'").replace('"', '\\"'))


def fmt_tokens(s):
    return sorted(re.findall(r"%(?:\d+\$)?[sdf]", s))


def validate():
    errors = []
    seen = set()
    en_tokens = {}
    for k, d in S:
        if k in seen:
            errors.append(f"duplicate key {k}")
        seen.add(k)
        en_tokens[k] = fmt_tokens(d["en"])
        for loc in LOCALES:
            v = d[loc]
            if not v or not v.strip():
                errors.append(f"{k}/{loc}: empty")
            low = v.lower()
            for b in BANNED:
                if b in low:
                    errors.append(f"{k}/{loc}: banned word '{b}' -> {v}")
            if fmt_tokens(v) != en_tokens[k]:
                errors.append(f"{k}/{loc}: format tokens {fmt_tokens(v)} != {en_tokens[k]}")
        if len(d["en"]) > 220:
            errors.append(f"{k}: en too long ({len(d['en'])})")
    for loc in LOCALES:
        name = dict(S)["app_name"][loc]
        if len(name) > 30:
            errors.append(f"app_name/{loc} > 30 chars: {len(name)}")
    if errors:
        raise SystemExit("VALIDATION FAILED:\n" + "\n".join(errors))


def write_strings():
    validate()
    for loc in LOCALES:
        folder = os.path.join(RES, DIRS[loc])
        os.makedirs(folder, exist_ok=True)
        lines = ['<?xml version="1.0" encoding="utf-8"?>', "<resources>"]
        if loc == "en":
            lines.append("    <!-- 기본(영어) 문자열 — 지원하지 않는 언어는 이 값으로 표시된다. -->")
        for k, d in S:
            lines.append(f'    <string name="{k}">{xml_escape(d[loc])}</string>')
        if loc == "en":
            lines.append("")
            lines.append("    <!-- 번역하지 않는 값 -->")
            for k, v in UNTRANSLATED:
                lines.append(f'    <string name="{k}" translatable="false">{xml_escape(v)}</string>')
        lines.append("</resources>")
        with open(os.path.join(folder, "strings.xml"), "w", encoding="utf-8") as f:
            f.write("\n".join(lines) + "\n")
    print(f"strings: {len(S)} keys x {len(LOCALES)} locales -> {RES}")


if __name__ == "__main__":
    write_strings()
