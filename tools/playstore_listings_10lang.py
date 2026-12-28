#!/usr/bin/env python3
"""초간단 2048 Play Store 등록 문구 10개 언어 생성·검증 (JSON + MD)."""
import json
import os

OUT_DIR = "/workspace/downloads/game-2048-store-v1.0.0"
PRIVACY = "https://jootaanim.github.io/game-2048/privacy-policy.html"
CONTACT = "https://jootaanim.github.io/game-2048/contact.html"
LIMITS = {"title": 30, "short_description": 80, "full_description": 4000, "release_notes": 500}

L = []


def add(locale, language, title, short, full, notes):
    L.append({
        "locale": locale, "language": language,
        "title": title.strip(), "short_description": short.strip(),
        "full_description": full.strip(), "release_notes": notes.strip(),
    })


add("ko-KR", "ko", "초간단 2048",
    "같은 숫자를 합쳐 2048까지! 스와이프·방향키, 실행 취소, 이어하기, 3가지 보드 크기.",
    """스와이프 한 번이면 충분한 가장 간단한 2048 퍼즐입니다.

같은 숫자 두 개가 만나면 하나로 합쳐지고, 합칠 때마다 점수가 쌓여요. 2048 타일을 만들면 축하 카드가 뜨고, “계속하기”로 끝없이 더 높은 타일에 도전할 수 있어요. 실수했다 싶으면 최대 10번까지 되돌리면 되고, 앱을 닫아도 진행 상태는 자동으로 저장돼요.

■ 부드러운 2048 퍼즐
• 상·하·좌·우 스와이프 제스처와 키보드 방향키(또는 W·A·S·D) 지원
• 합쳐진 타일은 살짝 커졌다 돌아오고, 새 타일은 작게 나타나는 시각 피드백
• 한 번의 이동에서 타일은 한 번만 합쳐지는 정확한 2048 규칙
• 점수와 최고 점수를 한눈에

■ 편리한 기능
• 실행 취소 최대 10회 — 남은 횟수를 버튼에 표시
• 새 게임 — 점수가 있을 때는 한 번 확인 후 시작
• 진행 상태 자동 저장 — 앱을 다시 열면 그 자리에서 이어하기
• 2048 달성 축하 카드와 계속하기(끝없이 플레이)
• 게임 오버 감지와 다시 시작 버튼
• 보드 크기 3×3 · 4×4 · 5×5 — 크기마다 진행 중인 게임을 따로 저장
• 진동·소리 피드백(설정에서 켜기/끄기)

■ 기록
• 보드 크기별 최고 점수, 최고 타일, 플레이 횟수, 2048 클리어 횟수
• 기록은 기기에만 저장되며, 기록 화면에서 한 번에 초기화할 수 있어요

■ 깔끔한 화면
• 넓은 여백과 둥근 카드의 모던한 디자인
• 라이트 모드와 다크 모드 모두 높은 가독성(시스템 설정 따르기 · 라이트 · 다크 선택)
• 10개 언어 지원: 한국어, 영어, 일본어, 중국어 번체, 스페인어, 포르투갈어(브라질), 독일어, 프랑스어, 인도네시아어, 베트남어

■ 문의하기 · 앱 정보
• 헤더의 i 버튼이나 설정에서 문의하기 화면을 열 수 있어요
• 운영자 psdus · 이메일 psdus0331@gmail.com (메일 보내기 · 이메일 복사)
• 문의 페이지: """ + CONTACT + """

■ 개인정보와 광고
• 게임 진행 상태·기록·설정은 기기 안에만 저장되며 외부 서버로 전송하지 않습니다
• 회원가입·로그인·계정이 없습니다
• 하단에는 Google AdMob 배너 광고가 표시되며, 광고 게재를 위해 인터넷 권한과 광고 ID를 사용합니다
• 개인정보처리방침: """ + PRIVACY,
    "v1.0.0 첫 출시 — 2048 퍼즐, 실행 취소 10회, 자동 저장 이어하기, 3×3·4×4·5×5 보드, 보드별 기록, 다크 모드, 10개 언어")

add("en-US", "en", "Simple 2048",
    "Merge matching tiles to 2048! Swipe or arrows, undo, auto-save, 3 board sizes.",
    """The simplest 2048 puzzle — one swipe is all it takes.

Two matching tiles merge into one, and every merge adds to your score. Make a 2048 tile and a celebration card appears — tap “Keep going” to chase even higher tiles endlessly. If you slip up, undo up to 10 moves, and your game is saved automatically when you close the app.

■ Smooth 2048 gameplay
• Swipe up, down, left or right, or use the keyboard arrow keys (WASD works too)
• Merged tiles pop back into place and new tiles fade in
• Accurate 2048 rules — each tile merges only once per move
• Score and best score at a glance

■ Handy features
• Undo up to 10 moves — remaining undos shown on the button
• New game — asks once when you already have a score
• Auto-save — reopen the app and pick up right where you left off
• 2048 celebration card with Keep going (endless play)
• Game over detection with a restart button
• Board sizes 3×3, 4×4 and 5×5 — each keeps its own game in progress
• Vibration and sound feedback (toggle in Settings)

■ Records
• Best score, best tile, games played and 2048 clears for each board size
• Records stay on your device and can be cleared in one tap

■ Clean design
• Roomy spacing and rounded cards in a modern style
• High contrast in both light and dark mode (System, Light or Dark)
• 10 languages: Korean, English, Japanese, Traditional Chinese, Spanish, Portuguese (Brazil), German, French, Indonesian, Vietnamese

■ Contact & app info
• Open the contact screen from the i button in the header or from Settings
• Developer psdus · email psdus0331@gmail.com (send email · copy email)
• Contact page: """ + CONTACT + """

■ Privacy & ads
• Game progress, records and settings are stored only on your device and never sent to a server
• No sign-up, log-in or account
• A Google AdMob banner is shown at the bottom; internet access and the advertising ID may be used for ads
• Privacy policy: """ + PRIVACY,
    "v1.0.0 first release — 2048 puzzle, undo up to 10 moves, auto-save continue, 3×3/4×4/5×5 boards, per-board records, dark mode, 10 languages")

add("ja-JP", "ja", "シンプル 2048",
    "同じ数字を合わせて2048へ！スワイプ・矢印キー、元に戻す、自動保存、3つのボードサイズ。",
    """スワイプひとつで遊べる、いちばんシンプルな 2048 パズルです。

同じ数字が二つ出会うとひとつに合わさり、合わせるたびにスコアが増えていきます。2048 のタイルを作るとお祝いカードが表示され、「続ける」でさらに高いタイルをどこまでも目指せます。失敗したら最大10回まで元に戻せて、アプリを閉じても進行状況は自動で保存されます。

■ なめらかな 2048 ゲーム
• 上下左右のスワイプ操作とキーボードの矢印キー（W・A・S・D も対応）
• 合わさったタイルは少し弾み、新しいタイルは小さく現れる演出
• 1回の移動でタイルは1回だけ合わさる正確な 2048 ルール
• スコアとベストスコアをひと目で確認

■ 便利な機能
• 元に戻す（最大10回）— 残り回数をボタンに表示
• 新しいゲーム — スコアがあるときは一度確認してから開始
• 進行状況の自動保存 — アプリを開き直すと続きから再開
• 2048 達成のお祝いカードと「続ける」（エンドレスプレイ）
• ゲームオーバー判定と再スタートボタン
• ボードサイズ 3×3・4×4・5×5 — サイズごとに進行中のゲームを個別に保存
• 振動・サウンドのフィードバック（設定でオン/オフ）

■ 記録
• ボードサイズごとのベストスコア、最高タイル、プレイ回数、2048 クリア回数
• 記録は端末内にのみ保存され、記録画面からまとめてリセットできます

■ すっきりした画面
• 余白広めの丸いカードを使ったモダンなデザイン
• ライト・ダークどちらも高い視認性（システム設定に従う・ライト・ダークを選択）
• 10言語対応：韓国語、英語、日本語、繁体字中国語、スペイン語、ポルトガル語（ブラジル）、ドイツ語、フランス語、インドネシア語、ベトナム語

■ お問い合わせ・アプリ情報
• ヘッダーの i ボタンまたは設定からお問い合わせ画面を開けます
• 運営者 psdus · メール psdus0331@gmail.com（メールを送る・メールをコピー）
• お問い合わせページ: """ + CONTACT + """

■ プライバシーと広告
• ゲームの進行状況・記録・設定は端末内にのみ保存され、外部サーバーには送信されません
• 会員登録・ログイン・アカウントはありません
• 画面下部に Google AdMob のバナー広告を表示します。広告配信のためインターネット接続と広告 ID を使用することがあります
• プライバシーポリシー: """ + PRIVACY,
    "v1.0.0 初回リリース — 2048 パズル、最大10回の元に戻す、自動保存で続きから、3×3・4×4・5×5 ボード、サイズ別記録、ダークモード、10言語対応")

add("zh-TW", "zh-TW", "簡易 2048",
    "合併相同數字拼出 2048！滑動或方向鍵、復原、自動儲存、3 種盤面大小。",
    """一滑就能玩的極簡 2048 益智遊戲。

兩個相同數字相遇就會合併成一個，每次合併都會增加分數。拼出 2048 方塊後會出現慶祝卡片，按「繼續」就能不斷挑戰更高的數字。走錯了可以最多復原 10 步，關閉應用程式也會自動儲存進度。

■ 流暢的 2048 遊戲
• 上、下、左、右滑動，或使用鍵盤方向鍵（也支援 W·A·S·D）
• 合併的方塊會稍微彈起，新方塊會以小尺寸淡入
• 精確的 2048 規則：每次移動中每個方塊只合併一次
• 分數與最高分一眼可見

■ 便利功能
• 復原最多 10 步 — 按鈕上顯示剩餘次數
• 新遊戲 — 已有分數時會先確認一次
• 自動儲存進度 — 重新開啟應用程式即可從原位繼續
• 達成 2048 的慶祝卡片與「繼續」（無盡模式）
• 遊戲結束偵測與重新開始按鈕
• 盤面大小 3×3、4×4、5×5 — 每種大小各自儲存進行中的遊戲
• 震動與音效回饋（可在設定中開關）

■ 紀錄
• 各盤面大小的最高分數、最高方塊、遊玩次數、2048 達成次數
• 紀錄只儲存在本機，可在紀錄畫面一鍵重設

■ 簡潔畫面
• 寬敞留白與圓角卡片的現代設計
• 淺色與深色模式都保持高對比（跟隨系統、淺色、深色）
• 支援 10 種語言：韓文、英文、日文、繁體中文、西班牙文、葡萄牙文（巴西）、德文、法文、印尼文、越南文

■ 聯絡與應用程式資訊
• 從標題列的 i 按鈕或設定即可開啟聯絡畫面
• 營運者 psdus · 電子郵件 psdus0331@gmail.com（寄送郵件、複製郵件）
• 聯絡頁面：""" + CONTACT + """

■ 隱私與廣告
• 遊戲進度、紀錄與設定只儲存在本機，不會傳送到伺服器
• 無需註冊、登入或帳號
• 畫面下方顯示 Google AdMob 橫幅廣告，廣告投放可能會使用網路連線與廣告 ID
• 隱私權政策：""" + PRIVACY,
    "v1.0.0 首次推出 — 2048 益智遊戲、最多復原 10 步、自動儲存續玩、3×3·4×4·5×5 盤面、各盤面紀錄、深色模式、10 種語言")

add("es-ES", "es", "2048 Simple",
    "¡Combina hasta 2048! Desliza o flechas, deshacer, guardado auto, 3 tableros.",
    """El rompecabezas 2048 más sencillo: basta con un deslizamiento.

Dos fichas iguales se fusionan en una y cada fusión suma puntos. Cuando consigues la ficha 2048 aparece una tarjeta de felicitación: pulsa «Continuar» para buscar fichas aún más altas sin límite. Si te equivocas, deshaz hasta 10 jugadas, y tu partida se guarda automáticamente al cerrar la app.

■ Juego 2048 fluido
• Desliza hacia arriba, abajo, izquierda o derecha, o usa las flechas del teclado (WASD también)
• Las fichas fusionadas rebotan un poco y las nuevas aparecen con un fundido
• Reglas exactas del 2048: cada ficha se fusiona solo una vez por jugada
• Puntuación y mejor puntuación a la vista

■ Funciones prácticas
• Deshacer hasta 10 jugadas — las restantes se muestran en el botón
• Nueva partida — pide confirmación si ya tienes puntos
• Guardado automático — vuelve a abrir la app y sigue donde lo dejaste
• Tarjeta de celebración al lograr 2048 y «Continuar» (juego sin fin)
• Detección de fin del juego con botón de reinicio
• Tamaños de tablero 3×3, 4×4 y 5×5 — cada tamaño guarda su propia partida
• Vibración y sonido (se activan o desactivan en Ajustes)

■ Récords
• Mejor puntuación, mejor ficha, partidas jugadas y veces 2048 por tamaño de tablero
• Los récords se guardan solo en el dispositivo y se pueden borrar de una vez

■ Diseño limpio
• Espacios amplios y tarjetas redondeadas con estilo moderno
• Alto contraste en modo claro y oscuro (Sistema, Claro u Oscuro)
• 10 idiomas: coreano, inglés, japonés, chino tradicional, español, portugués (Brasil), alemán, francés, indonesio y vietnamita

■ Contacto e información
• Abre la pantalla de contacto desde el botón i del encabezado o desde Ajustes
• Desarrollador psdus · correo psdus0331@gmail.com (enviar correo · copiar correo)
• Página de contacto: """ + CONTACT + """

■ Privacidad y anuncios
• El progreso, los récords y los ajustes se guardan solo en el dispositivo y nunca se envían a un servidor
• Sin registro, inicio de sesión ni cuenta
• En la parte inferior se muestra un anuncio de banner de Google AdMob; para mostrarlo se puede usar la conexión a internet y el ID de publicidad
• Política de privacidad: """ + PRIVACY,
    "v1.0.0 primer lanzamiento — puzle 2048, deshacer hasta 10 jugadas, guardado automático, tableros 3×3/4×4/5×5, récords por tablero, modo oscuro, 10 idiomas")

add("pt-BR", "pt-BR", "2048 Simples",
    "Junte peças até 2048! Deslize ou setas, desfazer, salvamento auto, 3 tabuleiros.",
    """O quebra-cabeça 2048 mais simples: basta um deslize.

Duas peças iguais se juntam em uma, e cada junção soma pontos. Ao criar a peça 2048 aparece um cartão de parabéns: toque em “Continuar” para buscar peças ainda maiores sem parar. Se errar, desfaça até 10 jogadas, e seu jogo é salvo automaticamente ao fechar o app.

■ Jogo 2048 suave
• Deslize para cima, baixo, esquerda ou direita, ou use as setas do teclado (WASD também funciona)
• As peças juntadas dão um pulinho e as novas aparecem suavemente
• Regras exatas do 2048: cada peça se junta só uma vez por jogada
• Pontuação e melhor pontuação à vista

■ Recursos práticos
• Desfazer até 10 jogadas — o restante aparece no botão
• Novo jogo — pede confirmação quando você já tem pontos
• Salvamento automático — reabra o app e continue de onde parou
• Cartão de parabéns ao chegar em 2048 e “Continuar” (modo sem fim)
• Detecção de fim de jogo com botão de reiniciar
• Tamanhos de tabuleiro 3×3, 4×4 e 5×5 — cada tamanho guarda seu próprio jogo
• Vibração e som (ligue ou desligue em Configurações)

■ Recordes
• Melhor pontuação, melhor peça, partidas jogadas e vezes 2048 por tamanho de tabuleiro
• Os recordes ficam só no aparelho e podem ser apagados de uma vez

■ Visual limpo
• Espaçamento amplo e cartões arredondados com visual moderno
• Alto contraste nos modos claro e escuro (Sistema, Claro ou Escuro)
• 10 idiomas: coreano, inglês, japonês, chinês tradicional, espanhol, português (Brasil), alemão, francês, indonésio e vietnamita

■ Contato e informações do app
• Abra a tela de contato pelo botão i do cabeçalho ou em Configurações
• Desenvolvedor psdus · e-mail psdus0331@gmail.com (enviar e-mail · copiar e-mail)
• Página de contato: """ + CONTACT + """

■ Privacidade e anúncios
• O progresso, os recordes e as configurações ficam salvos só no aparelho e nunca são enviados a um servidor
• Sem cadastro, login ou conta
• Um anúncio em banner do Google AdMob aparece na parte de baixo; a conexão com a internet e o ID de publicidade podem ser usados para anúncios
• Política de privacidade: """ + PRIVACY,
    "v1.0.0 primeiro lançamento — quebra-cabeça 2048, desfazer até 10 jogadas, continuar com salvamento automático, tabuleiros 3×3/4×4/5×5, recordes por tabuleiro, modo escuro, 10 idiomas")

add("de-DE", "de", "Einfaches 2048",
    "Gleiche Zahlen zu 2048! Wischen oder Pfeile, Rückgängig, Auto-Save, 3 Felder.",
    """Das einfachste 2048-Rätsel — ein Wischen genügt.

Zwei gleiche Kacheln verschmelzen zu einer, und jedes Verschmelzen bringt Punkte. Bei einer 2048-Kachel erscheint eine Glückwunschkarte: Tippe auf „Weiterspielen“, um endlos nach noch höheren Kacheln zu jagen. Ein Fehler lässt sich bis zu 10 Züge lang rückgängig machen, und dein Spielstand wird beim Schließen der App automatisch gespeichert.

■ Geschmeidiges 2048-Spiel
• Nach oben, unten, links oder rechts wischen oder die Pfeiltasten der Tastatur nutzen (WASD geht auch)
• Verschmolzene Kacheln federn kurz auf, neue Kacheln erscheinen sanft
• Exakte 2048-Regeln: Jede Kachel verschmilzt pro Zug nur einmal
• Punkte und Bestwert auf einen Blick

■ Praktische Funktionen
• Rückgängig bis zu 10 Züge — die restlichen Züge stehen auf dem Button
• Neues Spiel — fragt einmal nach, wenn schon Punkte vorhanden sind
• Auto-Speichern — App neu öffnen und genau dort weitermachen
• Glückwunschkarte bei 2048 mit „Weiterspielen“ (Endlosmodus)
• Spiel-vorbei-Erkennung mit Neustart-Button
• Feldgrößen 3×3, 4×4 und 5×5 — jede Größe speichert ihr eigenes laufendes Spiel
• Vibration und Ton (in den Einstellungen ein- oder ausschaltbar)

■ Rekorde
• Bestwert, beste Kachel, gespielte Partien und 2048-Erfolge je Feldgröße
• Rekorde bleiben nur auf dem Gerät und lassen sich mit einem Tipp löschen

■ Klare Gestaltung
• Viel Weißraum und abgerundete Karten im modernen Stil
• Hoher Kontrast in hellem und dunklem Design (System, Hell oder Dunkel)
• 10 Sprachen: Koreanisch, Englisch, Japanisch, traditionelles Chinesisch, Spanisch, Portugiesisch (Brasilien), Deutsch, Französisch, Indonesisch, Vietnamesisch

■ Kontakt & App-Info
• Den Kontaktbildschirm öffnest du über den i-Button oben oder in den Einstellungen
• Entwickler psdus · E-Mail psdus0331@gmail.com (E-Mail senden · E-Mail kopieren)
• Kontaktseite: """ + CONTACT + """

■ Datenschutz & Werbung
• Spielfortschritt, Rekorde und Einstellungen werden nur auf dem Gerät gespeichert und nie an einen Server gesendet
• Keine Anmeldung, kein Login, kein Konto
• Unten wird ein Google AdMob Banner angezeigt; für Anzeigen können Internetzugang und Werbe-ID verwendet werden
• Datenschutzerklärung: """ + PRIVACY,
    "v1.0.0 erste Version — 2048-Rätsel, bis zu 10-mal rückgängig, Auto-Speichern zum Weiterspielen, Felder 3×3/4×4/5×5, Rekorde pro Feld, dunkles Design, 10 Sprachen")

add("fr-FR", "fr", "2048 Simple",
    "Fusionnez jusqu’à 2048 ! Glisser, flèches, annuler, sauvegarde auto, 3 grilles.",
    """Le puzzle 2048 le plus simple : un glissement suffit.

Deux tuiles identiques fusionnent en une, et chaque fusion ajoute des points. Quand vous créez une tuile 2048, une carte de félicitations apparaît : appuyez sur « Continuer » pour viser sans fin des tuiles toujours plus grandes. En cas d’erreur, annulez jusqu’à 10 coups, et votre partie est enregistrée automatiquement à la fermeture de l’appli.

■ Un jeu 2048 fluide
• Glissez vers le haut, le bas, la gauche ou la droite, ou utilisez les flèches du clavier (ZQSD/WASD aussi)
• Les tuiles fusionnées rebondissent légèrement et les nouvelles apparaissent en douceur
• Règles exactes du 2048 : chaque tuile ne fusionne qu’une fois par coup
• Score et meilleur score en un coup d’œil

■ Fonctions pratiques
• Annuler jusqu’à 10 coups — le nombre restant s’affiche sur le bouton
• Nouvelle partie — demande une confirmation si vous avez déjà des points
• Sauvegarde automatique — rouvrez l’appli et reprenez où vous en étiez
• Carte de félicitations à 2048 et « Continuer » (mode sans fin)
• Détection de fin de partie avec bouton pour recommencer
• Tailles de grille 3×3, 4×4 et 5×5 — chaque taille garde sa propre partie en cours
• Vibration et son (à activer ou désactiver dans Paramètres)

■ Records
• Meilleur score, meilleure tuile, parties jouées et réussites 2048 par taille de grille
• Les records restent sur l’appareil et se suppriment d’un seul geste

■ Design épuré
• Beaucoup d’espace et des cartes arrondies au style moderne
• Contraste élevé en mode clair comme sombre (Système, Clair ou Sombre)
• 10 langues : coréen, anglais, japonais, chinois traditionnel, espagnol, portugais (Brésil), allemand, français, indonésien, vietnamien

■ Contact et infos
• Ouvrez l’écran de contact depuis le bouton i de l’en-tête ou depuis Paramètres
• Développeur psdus · e-mail psdus0331@gmail.com (envoyer un e-mail · copier l’e-mail)
• Page de contact : """ + CONTACT + """

■ Confidentialité et publicité
• La progression, les records et les réglages sont enregistrés uniquement sur l’appareil et ne sont jamais envoyés à un serveur
• Sans inscription, connexion ni compte
• Une bannière Google AdMob s’affiche en bas ; la connexion internet et l’ID publicitaire peuvent servir aux annonces
• Politique de confidentialité : """ + PRIVACY,
    "v1.0.0 première sortie — puzzle 2048, annuler jusqu’à 10 coups, sauvegarde auto et reprise, grilles 3×3/4×4/5×5, records par grille, mode sombre, 10 langues")

add("id-ID", "id", "2048 Sederhana",
    "Gabungkan sampai 2048! Geser atau panah, urungkan, simpan otomatis, 3 papan.",
    """Teka-teki 2048 paling sederhana — cukup satu geseran.

Dua angka yang sama bergabung menjadi satu, dan setiap gabungan menambah skor. Saat kamu membuat angka 2048, kartu selamat muncul: tekan “Lanjutkan” untuk mengejar angka yang lebih tinggi tanpa batas. Kalau salah langkah, urungkan hingga 10 langkah, dan permainanmu otomatis tersimpan saat aplikasi ditutup.

■ Permainan 2048 yang mulus
• Geser ke atas, bawah, kiri, atau kanan, atau gunakan tombol panah keyboard (WASD juga bisa)
• Angka yang bergabung memantul sedikit dan angka baru muncul perlahan
• Aturan 2048 yang tepat: setiap angka hanya bergabung sekali per langkah
• Skor dan skor terbaik terlihat sekilas

■ Fitur praktis
• Urungkan hingga 10 langkah — sisa langkah tampil di tombol
• Permainan baru — meminta konfirmasi jika skormu sudah ada
• Simpan otomatis — buka lagi aplikasi dan lanjutkan dari posisi terakhir
• Kartu selamat saat mencapai 2048 dan “Lanjutkan” (mode tanpa akhir)
• Deteksi permainan selesai dengan tombol mulai ulang
• Ukuran papan 3×3, 4×4, dan 5×5 — tiap ukuran menyimpan permainannya sendiri
• Getaran dan suara (bisa diatur di Pengaturan)

■ Rekor
• Skor terbaik, angka tertinggi, jumlah bermain, dan capai 2048 per ukuran papan
• Rekor hanya disimpan di perangkat dan bisa dihapus sekaligus

■ Tampilan bersih
• Ruang lega dan kartu bersudut membulat bergaya modern
• Kontras tinggi di mode terang maupun gelap (Sistem, Terang, atau Gelap)
• 10 bahasa: Korea, Inggris, Jepang, Mandarin Tradisional, Spanyol, Portugis (Brasil), Jerman, Prancis, Indonesia, Vietnam

■ Kontak & info aplikasi
• Buka layar kontak lewat tombol i di bagian atas atau dari Pengaturan
• Pengembang psdus · email psdus0331@gmail.com (kirim email · salin email)
• Halaman kontak: """ + CONTACT + """

■ Privasi & iklan
• Progres permainan, rekor, dan pengaturan hanya disimpan di perangkat ini dan tidak pernah dikirim ke server
• Tanpa daftar, masuk, atau akun
• Banner Google AdMob tampil di bagian bawah; akses internet dan ID iklan bisa digunakan untuk iklan
• Kebijakan privasi: """ + PRIVACY,
    "v1.0.0 rilis pertama — teka-teki 2048, urungkan hingga 10 langkah, lanjutkan dengan simpan otomatis, papan 3×3/4×4/5×5, rekor per papan, mode gelap, 10 bahasa")

add("vi-VN", "vi", "2048 Đơn Giản",
    "Ghép số đến 2048! Vuốt hoặc phím mũi tên, hoàn tác, tự lưu, 3 cỡ bàn.",
    """Trò chơi 2048 đơn giản nhất — chỉ cần một cú vuốt.

Hai ô số giống nhau sẽ ghép thành một, và mỗi lần ghép đều cộng thêm điểm. Khi tạo được ô 2048, thẻ chúc mừng sẽ hiện ra: nhấn “Tiếp tục” để chinh phục những ô số cao hơn mãi mãi. Nếu đi nhầm, bạn có thể hoàn tác tối đa 10 nước, và tiến trình được tự động lưu khi đóng ứng dụng.

■ Lối chơi 2048 mượt mà
• Vuốt lên, xuống, trái hoặc phải, hoặc dùng phím mũi tên bàn phím (WASD cũng được)
• Ô số ghép lại nảy nhẹ và ô mới xuất hiện dịu dàng
• Luật 2048 chính xác: mỗi ô chỉ ghép một lần trong một nước
• Điểm và điểm cao nhất hiển thị ngay

■ Tính năng tiện lợi
• Hoàn tác tối đa 10 nước — số nước còn lại hiển thị trên nút
• Ván mới — hỏi xác nhận một lần nếu đã có điểm
• Tự động lưu — mở lại ứng dụng và chơi tiếp đúng chỗ
• Thẻ chúc mừng khi đạt 2048 và “Tiếp tục” (chế độ không kết thúc)
• Phát hiện hết lượt với nút bắt đầu lại
• Kích thước bàn 3×3, 4×4 và 5×5 — mỗi kích thước lưu ván chơi riêng
• Rung và âm thanh (bật/tắt trong Cài đặt)

■ Kỷ lục
• Điểm cao nhất, ô số cao nhất, số lần chơi và số lần đạt 2048 theo từng kích thước bàn
• Kỷ lục chỉ lưu trên thiết bị và có thể xóa tất cả một lần

■ Giao diện gọn gàng
• Nhiều khoảng trắng và thẻ bo góc theo phong cách hiện đại
• Độ tương phản cao ở cả chế độ sáng và tối (Hệ thống, Sáng hoặc Tối)
• Hỗ trợ 10 ngôn ngữ: Hàn Quốc, Anh, Nhật, Trung phồn thể, Tây Ban Nha, Bồ Đào Nha (Brasil), Đức, Pháp, Indonesia, Việt Nam

■ Liên hệ & thông tin ứng dụng
• Mở màn hình liên hệ từ nút i trên tiêu đề hoặc trong Cài đặt
• Nhà phát triển psdus · email psdus0331@gmail.com (gửi email · sao chép email)
• Trang liên hệ: """ + CONTACT + """

■ Quyền riêng tư & quảng cáo
• Tiến trình chơi, kỷ lục và cài đặt chỉ lưu trên thiết bị này và không bao giờ gửi lên máy chủ
• Không cần đăng ký, đăng nhập hay tài khoản
• Biểu ngữ Google AdMob hiển thị ở cuối màn hình; quyền truy cập internet và ID quảng cáo có thể được dùng cho quảng cáo
• Chính sách quyền riêng tư: """ + PRIVACY,
    "v1.0.0 phát hành đầu tiên — trò chơi 2048, hoàn tác tối đa 10 nước, tự động lưu để chơi tiếp, bàn 3×3/4×4/5×5, kỷ lục theo bàn, chế độ tối, 10 ngôn ngữ")


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    errors = []
    for x in L:
        for k, lim in LIMITS.items():
            if len(x[k]) > lim:
                errors.append(f"{x['locale']} {k} too long: {len(x[k])} > {lim}")
            if len(x[k]) == 0:
                errors.append(f"{x['locale']} {k} empty")
        for k in ("title", "short_description", "full_description", "release_notes"):
            low = x[k].lower()
            for b in ("\ud1a0\uc2a4", "to" + "ss", "\ud53c\ud06c", "pic" + "kle"):
                if b in low:
                    errors.append(f"{x['locale']} {k} has banned word '{b}'")
    if errors:
        raise SystemExit("VALIDATION FAILED:\n" + "\n".join(errors))

    doc = {
        "app": "초간단 2048 (Simple 2048)",
        "package": "com.jootaanim.game2048",
        "version_name": "1.0.0",
        "version_code": 1,
        "generated_on": "2026-12-29",
        "primary_language": "ko-KR",
        "privacy_policy_url": PRIVACY,
        "contact_page_url": CONTACT,
        "contact_email": "psdus0331@gmail.com",
        "limits": LIMITS,
        "supported_locales": [x["locale"] for x in L],
        "listings": L,
    }
    with open(os.path.join(OUT_DIR, "playstore_listings_10lang.json"), "w", encoding="utf-8") as f:
        json.dump(doc, f, ensure_ascii=False, indent=2)

    md = ["# 초간단 2048 v1.0.0 — Play Store 등록 문구 (10개 언어)", ""]
    md.append("- 패키지명: `com.jootaanim.game2048` · 버전 `1.0.0` (versionCode 1)")
    md.append(f"- 개인정보처리방침: {PRIVACY}")
    md.append(f"- 문의 페이지: {CONTACT}")
    md.append("- 문의: psdus0331@gmail.com")
    md.append("")
    for x in L:
        md.append(f"## {x['locale']} ({x['language']})")
        md.append("")
        md.append(f"**제목** ({len(x['title'])}/30): {x['title']}")
        md.append("")
        md.append(f"**간단 설명** ({len(x['short_description'])}/80): {x['short_description']}")
        md.append("")
        md.append(f"**출시 노트** ({len(x['release_notes'])}/500): {x['release_notes']}")
        md.append("")
        md.append(f"**전체 설명** ({len(x['full_description'])}/4000):")
        md.append("")
        md.append("```")
        md.append(x["full_description"])
        md.append("```")
        md.append("")
    with open(os.path.join(OUT_DIR, "playstore_listings_10lang.md"), "w", encoding="utf-8") as f:
        f.write("\n".join(md))

    for x in L:
        print(x["locale"], "title", len(x["title"]), "short", len(x["short_description"]),
              "full", len(x["full_description"]), "notes", len(x["release_notes"]))
    print("OK ->", OUT_DIR)


if __name__ == "__main__":
    main()
