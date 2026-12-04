# -*- coding: utf-8 -*-
"""Generates app/src/main/res/values*/strings.xml for every language.

Run:  python tools/strings.py
English (values/) is the fallback when the phone's language is not one of these.
"""
import os

ROOT = os.path.join(os.path.dirname(__file__), '..', 'app', 'src', 'main', 'res')

KEYS = [
 'play', 'continue_game', 'rules', 'settings', 'about', 'best', 'score', 'new_best', 'no_space', 'boom',
 'play_again', 'menu', 'resume', 'restart', 'paused', 'revive', 'combo', 'streak', 'chain',
 'praise_2', 'praise_3', 'praise_4', 'praise_streak', 'perfect', 'time_up', 'how_to',
 'secret_found', 'secret_title_hidden', 'secret_hint',
 'sr_center', 'sr_cross', 'sr_corner', 'sr_perfect', 'sr_triple', 'sr_edge', 'sr_color',
 'stats_line', 'secrets_found',
 'rule_secret', 'rule_secret_d', 'rule_living', 'rule_living_d', 'rule_3d', 'rule_3d_d',
 'rule_gravity', 'rule_gravity_d', 'rule_bombs', 'rule_bombs_d', 'rule_blitz', 'rule_blitz_d',
 'rules_intro', 'rules_bonus', 'play_rules', 'back',
 'language', 'language_system', 'music', 'sounds', 'vibration', 'shake', 'hints', 'theme',
 'theme_candy', 'theme_neon', 'theme_ocean', 'theme_jungle',
 'privacy', 'reset_scores', 'reset_confirm', 'yes', 'no',
 'version', 'about_hi', 'about_text', 'privacy_policy',
]

T = {}

T['en'] = dict(
 play='PLAY', continue_game='Continue', rules='Rules', settings='Settings', about='About', best='Best', score='Score',
 new_best='NEW BEST!', no_space='No more space!', boom='BOOM!', play_again='Play again', menu='Menu', resume='Resume',
 restart='Restart', paused='Paused', revive='Revive', combo='COMBO x%1$d!', streak='STREAK x%1$d', chain='CHAIN x%1$d!',
 praise_2='Great!', praise_3='Amazing!', praise_4='Unbelievable!', praise_streak='On fire!', perfect='BOARD CLEAR!',
 time_up="Time's up!", how_to='Drag shapes onto the board. Fill a row, column or 3×3 box!',
 secret_found='SECRET RULE FOUND!', secret_title_hidden='Secret rule', secret_hint='Something special gives +300. Can you find it?',
 sr_center='Blast the center box', sr_cross='Blast a row and a column together', sr_corner='Blast a corner box',
 sr_perfect='Clear the whole board', sr_triple='Blast 3 at once', sr_edge='Blast an edge line', sr_color='Blast a one-color line',
 stats_line='Lines: %1$d  •  Best combo: x%2$d', secrets_found='Secrets: %1$d',
 rule_secret='Secret Rule', rule_secret_d='A hidden goal changes every time. Discover it for +300!',
 rule_living='Living Blocks', rule_living_d='Some blocks are alive: they blink, watch you and grow every 3 moves.',
 rule_3d='3D Look', rule_3d_d='Chunky 3D cubes that tilt with your phone.',
 rule_gravity='Gravity', rule_gravity_d='After a blast, blocks fall down and can start chain reactions.',
 rule_bombs='Bombs', rule_bombs_d='Bomb blocks count down every move. Blast them before they reach 0!',
 rule_blitz='Blitz', rule_blitz_d='Place a shape before the timer ends, or stones drop in.',
 rules_intro='Mix extra rules for a brand new game. Harder rules give bonus points!',
 rules_bonus='Score bonus: +%1$d%%', play_rules='Play with these rules', back='Back',
 language='Language', language_system='Phone language', music='Music', sounds='Sounds', vibration='Vibration',
 shake='Screen shake', hints='Tutorial hints', theme='Theme',
 theme_candy='Candy', theme_neon='Neon', theme_ocean='Ocean', theme_jungle='Jungle',
 privacy='Privacy options', reset_scores='Reset scores', reset_confirm='Reset the best score and stats?', yes='Yes', no='No',
 version='Version %1$s', about_hi="Hi! I'm %1$d!",
 about_text='Sudoku Blast mixes the 9×9 sudoku grid with block blasting. No numbers, no stress: just drag, fill and blast! Thanks for playing ♥',
 privacy_policy='Privacy policy',
)

T['tr'] = dict(
 play='OYNA', continue_game='Devam et', rules='Kurallar', settings='Ayarlar', about='Hakkında', best='En iyi', score='Puan',
 new_best='YENİ REKOR!', no_space='Yer kalmadı!', boom='BUM!', play_again='Tekrar oyna', menu='Menü', resume='Devam',
 restart='Yeniden başla', paused='Duraklatıldı', revive='Canlan', combo='KOMBO x%1$d!', streak='SERİ x%1$d', chain='ZİNCİR x%1$d!',
 praise_2='Harika!', praise_3='Muhteşem!', praise_4='İnanılmaz!', praise_streak='Alev aldın!', perfect='TAHTA TEMİZ!',
 time_up='Süre bitti!', how_to='Şekilleri tahtaya sürükle. Satır, sütun veya 3×3 kutuyu doldur!',
 secret_found='GİZLİ KURAL BULUNDU!', secret_title_hidden='Gizli kural', secret_hint='Özel bir hareket +300 veriyor. Bulabilir misin?',
 sr_center='Ortadaki kutuyu patlat', sr_cross='Bir satır ve sütunu birlikte patlat', sr_corner='Köşe kutusunu patlat',
 sr_perfect='Tüm tahtayı temizle', sr_triple='Aynı anda 3 patlatma', sr_edge='Kenar çizgisini patlat', sr_color='Tek renkli bir çizgi patlat',
 stats_line='Çizgi: %1$d  •  En iyi kombo: x%2$d', secrets_found='Sırlar: %1$d',
 rule_secret='Gizli Kural', rule_secret_d='Her seferinde değişen gizli bir hedef var. Keşfet, +300 kazan!',
 rule_living='Yaşayan Bloklar', rule_living_d='Bazı bloklar canlı: göz kırpar, seni izler ve her 3 hamlede büyür.',
 rule_3d='3D Görünüm', rule_3d_d='Telefonla birlikte eğilen tombul 3D küpler.',
 rule_gravity='Yerçekimi', rule_gravity_d='Patlamadan sonra bloklar aşağı düşer ve zincirleme patlamalar başlatabilir.',
 rule_bombs='Bombalar', rule_bombs_d='Bomba bloklar her hamlede geri sayar. 0 olmadan patlat!',
 rule_blitz='Yıldırım', rule_blitz_d='Süre bitmeden bir şekil yerleştir, yoksa taşlar düşer.',
 rules_intro='Yepyeni bir oyun için ek kuralları karıştır. Zor kurallar bonus puan verir!',
 rules_bonus='Puan bonusu: +%%%1$d', play_rules='Bu kurallarla oyna', back='Geri',
 language='Dil', language_system='Telefon dili', music='Müzik', sounds='Sesler', vibration='Titreşim',
 shake='Ekran sarsıntısı', hints='Eğitim ipuçları', theme='Tema',
 theme_candy='Şeker', theme_neon='Neon', theme_ocean='Okyanus', theme_jungle='Orman',
 privacy='Gizlilik seçenekleri', reset_scores='Skorları sıfırla', reset_confirm='En iyi skor ve istatistikler sıfırlansın mı?', yes='Evet', no='Hayır',
 version='Sürüm %1$s', about_hi='Selam! Ben %1$d!',
 about_text='Sudoku Blast, 9×9 sudoku ızgarasını blok patlatmayla birleştirir. Rakam yok, stres yok: sürükle, doldur, patlat! Oynadığın için teşekkürler ♥',
 privacy_policy='Gizlilik politikası',
)

T['de'] = dict(
 play='SPIELEN', continue_game='Weiterspielen', rules='Regeln', settings='Einstellungen', about='Info', best='Rekord', score='Punkte',
 new_best='NEUER REKORD!', no_space='Kein Platz mehr!', boom='BUMM!', play_again='Nochmal', menu='Menü', resume='Weiter',
 restart='Neustart', paused='Pause', revive='Wiederbeleben', combo='KOMBO x%1$d!', streak='SERIE x%1$d', chain='KETTE x%1$d!',
 praise_2='Super!', praise_3='Fantastisch!', praise_4='Unglaublich!', praise_streak='Du brennst!', perfect='BRETT LEER!',
 time_up='Zeit um!', how_to='Ziehe Formen aufs Brett. Fülle eine Reihe, Spalte oder 3×3-Box!',
 secret_found='GEHEIME REGEL GEFUNDEN!', secret_title_hidden='Geheime Regel', secret_hint='Etwas Besonderes gibt +300. Findest du es?',
 sr_center='Sprenge die mittlere Box', sr_cross='Sprenge Reihe und Spalte zugleich', sr_corner='Sprenge eine Eckbox',
 sr_perfect='Leere das ganze Brett', sr_triple='Sprenge 3 auf einmal', sr_edge='Sprenge eine Randlinie', sr_color='Sprenge eine einfarbige Linie',
 stats_line='Linien: %1$d  •  Beste Kombo: x%2$d', secrets_found='Geheimnisse: %1$d',
 rule_secret='Geheime Regel', rule_secret_d='Ein verstecktes Ziel, jedes Mal neu. Finde es für +300!',
 rule_living='Lebende Blöcke', rule_living_d='Manche Blöcke leben: Sie blinzeln, schauen dich an und wachsen alle 3 Züge.',
 rule_3d='3D-Optik', rule_3d_d='Dicke 3D-Würfel, die sich mit dem Handy neigen.',
 rule_gravity='Schwerkraft', rule_gravity_d='Nach einer Explosion fallen Blöcke herunter und lösen Kettenreaktionen aus.',
 rule_bombs='Bomben', rule_bombs_d='Bombenblöcke zählen jeden Zug herunter. Sprenge sie vor der 0!',
 rule_blitz='Blitz', rule_blitz_d='Lege eine Form, bevor die Zeit abläuft, sonst fallen Steine.',
 rules_intro='Kombiniere Extraregeln für ein ganz neues Spiel. Schwere Regeln geben Bonuspunkte!',
 rules_bonus='Punktebonus: +%1$d%%', play_rules='Mit diesen Regeln spielen', back='Zurück',
 language='Sprache', language_system='Telefonsprache', music='Musik', sounds='Töne', vibration='Vibration',
 shake='Bildschirmwackeln', hints='Tutorial-Hinweise', theme='Design',
 theme_candy='Bonbon', theme_neon='Neon', theme_ocean='Ozean', theme_jungle='Dschungel',
 privacy='Datenschutzoptionen', reset_scores='Punkte zurücksetzen', reset_confirm='Rekord und Statistiken zurücksetzen?', yes='Ja', no='Nein',
 version='Version %1$s', about_hi='Hallo! Ich bin die %1$d!',
 about_text='Sudoku Blast verbindet das 9×9-Sudoku-Gitter mit Blöcke-Sprengen. Keine Zahlen, kein Stress: ziehen, füllen, sprengen! Danke fürs Spielen ♥',
 privacy_policy='Datenschutzerklärung',
)

T['es'] = dict(
 play='JUGAR', continue_game='Continuar', rules='Reglas', settings='Ajustes', about='Acerca de', best='Récord', score='Puntos',
 new_best='¡NUEVO RÉCORD!', no_space='¡Sin espacio!', boom='¡BUM!', play_again='Jugar otra vez', menu='Menú', resume='Seguir',
 restart='Reiniciar', paused='Pausa', revive='Revivir', combo='¡COMBO x%1$d!', streak='RACHA x%1$d', chain='¡CADENA x%1$d!',
 praise_2='¡Genial!', praise_3='¡Increíble!', praise_4='¡Alucinante!', praise_streak='¡Imparable!', perfect='¡TABLERO LIMPIO!',
 time_up='¡Se acabó el tiempo!', how_to='Arrastra las piezas al tablero. ¡Llena una fila, columna o caja 3×3!',
 secret_found='¡REGLA SECRETA ENCONTRADA!', secret_title_hidden='Regla secreta', secret_hint='Algo especial da +300. ¿Lo encuentras?',
 sr_center='Explota la caja central', sr_cross='Explota una fila y una columna a la vez', sr_corner='Explota una caja de esquina',
 sr_perfect='Limpia todo el tablero', sr_triple='Explota 3 a la vez', sr_edge='Explota una línea del borde', sr_color='Explota una línea de un color',
 stats_line='Líneas: %1$d  •  Mejor combo: x%2$d', secrets_found='Secretos: %1$d',
 rule_secret='Regla secreta', rule_secret_d='Un objetivo oculto que cambia cada vez. ¡Descúbrelo y gana +300!',
 rule_living='Bloques vivos', rule_living_d='Algunos bloques están vivos: parpadean, te miran y crecen cada 3 jugadas.',
 rule_3d='Aspecto 3D', rule_3d_d='Cubos 3D gorditos que se inclinan con tu móvil.',
 rule_gravity='Gravedad', rule_gravity_d='Tras una explosión, los bloques caen y pueden crear reacciones en cadena.',
 rule_bombs='Bombas', rule_bombs_d='Las bombas cuentan hacia atrás cada jugada. ¡Explótalas antes de llegar a 0!',
 rule_blitz='Contrarreloj', rule_blitz_d='Coloca una pieza antes de que acabe el tiempo o caerán piedras.',
 rules_intro='Mezcla reglas extra para un juego totalmente nuevo. ¡Las reglas difíciles dan puntos extra!',
 rules_bonus='Bonus de puntos: +%1$d%%', play_rules='Jugar con estas reglas', back='Atrás',
 language='Idioma', language_system='Idioma del teléfono', music='Música', sounds='Sonidos', vibration='Vibración',
 shake='Temblor de pantalla', hints='Pistas del tutorial', theme='Tema',
 theme_candy='Caramelo', theme_neon='Neón', theme_ocean='Océano', theme_jungle='Selva',
 privacy='Opciones de privacidad', reset_scores='Borrar puntuaciones', reset_confirm='¿Borrar el récord y las estadísticas?', yes='Sí', no='No',
 version='Versión %1$s', about_hi='¡Hola! ¡Soy el %1$d!',
 about_text='Sudoku Blast mezcla la cuadrícula 9×9 del sudoku con explotar bloques. Sin números ni estrés: ¡arrastra, llena y explota! Gracias por jugar ♥',
 privacy_policy='Política de privacidad',
)

T['fr'] = dict(
 play='JOUER', continue_game='Continuer', rules='Règles', settings='Paramètres', about='À propos', best='Record', score='Score',
 new_best='NOUVEAU RECORD !', no_space='Plus de place !', boom='BOUM !', play_again='Rejouer', menu='Menu', resume='Reprendre',
 restart='Recommencer', paused='Pause', revive='Revivre', combo='COMBO x%1$d !', streak='SÉRIE x%1$d', chain='CHAÎNE x%1$d !',
 praise_2='Super !', praise_3='Génial !', praise_4='Incroyable !', praise_streak='En feu !', perfect='PLATEAU VIDE !',
 time_up='Temps écoulé !', how_to='Glisse les formes sur la grille. Remplis une ligne, une colonne ou un carré 3×3 !',
 secret_found='RÈGLE SECRÈTE TROUVÉE !', secret_title_hidden='Règle secrète', secret_hint='Quelque chose de spécial donne +300. Le trouveras-tu ?',
 sr_center='Fais exploser le carré central', sr_cross='Une ligne et une colonne en même temps', sr_corner='Fais exploser un carré d\'angle',
 sr_perfect='Vide toute la grille', sr_triple='3 explosions d\'un coup', sr_edge='Fais exploser une ligne du bord', sr_color='Une ligne d\'une seule couleur',
 stats_line='Lignes : %1$d  •  Meilleur combo : x%2$d', secrets_found='Secrets : %1$d',
 rule_secret='Règle secrète', rule_secret_d='Un objectif caché qui change à chaque fois. Découvre-le pour +300 !',
 rule_living='Blocs vivants', rule_living_d='Certains blocs sont vivants : ils clignent, te regardent et grandissent tous les 3 coups.',
 rule_3d='Effet 3D', rule_3d_d='De gros cubes 3D qui s\'inclinent avec ton téléphone.',
 rule_gravity='Gravité', rule_gravity_d='Après une explosion, les blocs tombent et peuvent créer des réactions en chaîne.',
 rule_bombs='Bombes', rule_bombs_d='Les bombes décomptent à chaque coup. Fais-les exploser avant 0 !',
 rule_blitz='Blitz', rule_blitz_d='Place une forme avant la fin du chrono, sinon des pierres tombent.',
 rules_intro='Combine des règles en plus pour un tout nouveau jeu. Les règles difficiles donnent des bonus !',
 rules_bonus='Bonus de score : +%1$d %%', play_rules='Jouer avec ces règles', back='Retour',
 language='Langue', language_system='Langue du téléphone', music='Musique', sounds='Sons', vibration='Vibration',
 shake='Tremblement de l\'écran', hints='Astuces du tutoriel', theme='Thème',
 theme_candy='Bonbon', theme_neon='Néon', theme_ocean='Océan', theme_jungle='Jungle',
 privacy='Options de confidentialité', reset_scores='Réinitialiser les scores', reset_confirm='Réinitialiser le record et les statistiques ?', yes='Oui', no='Non',
 version='Version %1$s', about_hi='Salut ! Je suis le %1$d !',
 about_text='Sudoku Blast mélange la grille 9×9 du sudoku et l\'explosion de blocs. Pas de chiffres, pas de stress : glisse, remplis et explose ! Merci de jouer ♥',
 privacy_policy='Politique de confidentialité',
)

T['it'] = dict(
 play='GIOCA', continue_game='Continua', rules='Regole', settings='Impostazioni', about='Info', best='Record', score='Punti',
 new_best='NUOVO RECORD!', no_space='Spazio finito!', boom='BUM!', play_again='Gioca ancora', menu='Menu', resume='Riprendi',
 restart='Ricomincia', paused='Pausa', revive='Rinasci', combo='COMBO x%1$d!', streak='SERIE x%1$d', chain='CATENA x%1$d!',
 praise_2='Ottimo!', praise_3='Fantastico!', praise_4='Incredibile!', praise_streak='Sei in fiamme!', perfect='TAVOLA PULITA!',
 time_up='Tempo scaduto!', how_to='Trascina le forme sulla griglia. Riempi una riga, colonna o box 3×3!',
 secret_found='REGOLA SEGRETA TROVATA!', secret_title_hidden='Regola segreta', secret_hint='Qualcosa di speciale dà +300. Riesci a trovarlo?',
 sr_center='Fai esplodere il box centrale', sr_cross='Una riga e una colonna insieme', sr_corner='Fai esplodere un box d\'angolo',
 sr_perfect='Svuota tutta la griglia', sr_triple='3 esplosioni insieme', sr_edge='Fai esplodere una linea del bordo', sr_color='Una linea di un solo colore',
 stats_line='Linee: %1$d  •  Miglior combo: x%2$d', secrets_found='Segreti: %1$d',
 rule_secret='Regola segreta', rule_secret_d='Un obiettivo nascosto che cambia ogni volta. Scoprilo per +300!',
 rule_living='Blocchi viventi', rule_living_d='Alcuni blocchi sono vivi: sbattono gli occhi, ti guardano e crescono ogni 3 mosse.',
 rule_3d='Aspetto 3D', rule_3d_d='Cubi 3D paffuti che si inclinano con il telefono.',
 rule_gravity='Gravità', rule_gravity_d='Dopo un\'esplosione i blocchi cadono e possono creare reazioni a catena.',
 rule_bombs='Bombe', rule_bombs_d='Le bombe fanno il conto alla rovescia a ogni mossa. Falle esplodere prima dello 0!',
 rule_blitz='Blitz', rule_blitz_d='Piazza una forma prima che scada il tempo, o cadono le pietre.',
 rules_intro='Mescola regole extra per un gioco tutto nuovo. Le regole difficili danno punti bonus!',
 rules_bonus='Bonus punti: +%1$d%%', play_rules='Gioca con queste regole', back='Indietro',
 language='Lingua', language_system='Lingua del telefono', music='Musica', sounds='Suoni', vibration='Vibrazione',
 shake='Scossa dello schermo', hints='Suggerimenti tutorial', theme='Tema',
 theme_candy='Caramella', theme_neon='Neon', theme_ocean='Oceano', theme_jungle='Giungla',
 privacy='Opzioni privacy', reset_scores='Azzera punteggi', reset_confirm='Azzerare record e statistiche?', yes='Sì', no='No',
 version='Versione %1$s', about_hi='Ciao! Sono il %1$d!',
 about_text='Sudoku Blast unisce la griglia 9×9 del sudoku all\'esplosione di blocchi. Niente numeri, niente stress: trascina, riempi ed esplodi! Grazie per aver giocato ♥',
 privacy_policy='Informativa privacy',
)

T['pt'] = dict(
 play='JOGAR', continue_game='Continuar', rules='Regras', settings='Configurações', about='Sobre', best='Recorde', score='Pontos',
 new_best='NOVO RECORDE!', no_space='Sem espaço!', boom='BUM!', play_again='Jogar de novo', menu='Menu', resume='Continuar',
 restart='Reiniciar', paused='Pausado', revive='Reviver', combo='COMBO x%1$d!', streak='SEQUÊNCIA x%1$d', chain='CORRENTE x%1$d!',
 praise_2='Ótimo!', praise_3='Incrível!', praise_4='Inacreditável!', praise_streak='Pegando fogo!', perfect='TABULEIRO LIMPO!',
 time_up='Tempo esgotado!', how_to='Arraste as peças para o tabuleiro. Complete uma linha, coluna ou caixa 3×3!',
 secret_found='REGRA SECRETA ENCONTRADA!', secret_title_hidden='Regra secreta', secret_hint='Algo especial dá +300. Consegue descobrir?',
 sr_center='Exploda a caixa central', sr_cross='Exploda uma linha e uma coluna juntas', sr_corner='Exploda uma caixa do canto',
 sr_perfect='Limpe o tabuleiro inteiro', sr_triple='Exploda 3 de uma vez', sr_edge='Exploda uma linha da borda', sr_color='Exploda uma linha de uma só cor',
 stats_line='Linhas: %1$d  •  Melhor combo: x%2$d', secrets_found='Segredos: %1$d',
 rule_secret='Regra secreta', rule_secret_d='Um objetivo escondido que muda toda vez. Descubra e ganhe +300!',
 rule_living='Blocos vivos', rule_living_d='Alguns blocos estão vivos: piscam, olham para você e crescem a cada 3 jogadas.',
 rule_3d='Visual 3D', rule_3d_d='Cubos 3D fofinhos que se inclinam com o celular.',
 rule_gravity='Gravidade', rule_gravity_d='Depois de uma explosão, os blocos caem e podem criar reações em cadeia.',
 rule_bombs='Bombas', rule_bombs_d='As bombas fazem contagem regressiva a cada jogada. Exploda antes do 0!',
 rule_blitz='Blitz', rule_blitz_d='Coloque uma peça antes do tempo acabar, ou pedras vão cair.',
 rules_intro='Misture regras extras para um jogo novinho. Regras difíceis dão pontos bônus!',
 rules_bonus='Bônus de pontos: +%1$d%%', play_rules='Jogar com estas regras', back='Voltar',
 language='Idioma', language_system='Idioma do celular', music='Música', sounds='Sons', vibration='Vibração',
 shake='Tremor da tela', hints='Dicas do tutorial', theme='Tema',
 theme_candy='Doce', theme_neon='Neon', theme_ocean='Oceano', theme_jungle='Selva',
 privacy='Opções de privacidade', reset_scores='Zerar pontuações', reset_confirm='Zerar o recorde e as estatísticas?', yes='Sim', no='Não',
 version='Versão %1$s', about_hi='Oi! Eu sou o %1$d!',
 about_text='Sudoku Blast mistura a grade 9×9 do sudoku com explosão de blocos. Sem números, sem estresse: arraste, complete e exploda! Obrigado por jogar ♥',
 privacy_policy='Política de privacidade',
)

T['ru'] = dict(
 play='ИГРАТЬ', continue_game='Продолжить', rules='Правила', settings='Настройки', about='Об игре', best='Рекорд', score='Очки',
 new_best='НОВЫЙ РЕКОРД!', no_space='Нет места!', boom='БУМ!', play_again='Ещё раз', menu='Меню', resume='Продолжить',
 restart='Заново', paused='Пауза', revive='Ожить', combo='КОМБО x%1$d!', streak='СЕРИЯ x%1$d', chain='ЦЕПЬ x%1$d!',
 praise_2='Отлично!', praise_3='Потрясающе!', praise_4='Невероятно!', praise_streak='Жара!', perfect='ПОЛЕ ЧИСТО!',
 time_up='Время вышло!', how_to='Перетаскивай фигуры на поле. Заполни ряд, столбец или квадрат 3×3!',
 secret_found='ТАЙНОЕ ПРАВИЛО НАЙДЕНО!', secret_title_hidden='Тайное правило', secret_hint='Что-то особенное даёт +300. Найдёшь?',
 sr_center='Взорви центральный квадрат', sr_cross='Взорви ряд и столбец вместе', sr_corner='Взорви угловой квадрат',
 sr_perfect='Очисти всё поле', sr_triple='3 взрыва сразу', sr_edge='Взорви крайнюю линию', sr_color='Взорви линию одного цвета',
 stats_line='Линии: %1$d  •  Лучшее комбо: x%2$d', secrets_found='Секреты: %1$d',
 rule_secret='Тайное правило', rule_secret_d='Скрытая цель, каждый раз новая. Найди её и получи +300!',
 rule_living='Живые блоки', rule_living_d='Некоторые блоки живые: моргают, следят за тобой и растут каждые 3 хода.',
 rule_3d='3D-вид', rule_3d_d='Пухлые 3D-кубики, которые наклоняются вместе с телефоном.',
 rule_gravity='Гравитация', rule_gravity_d='После взрыва блоки падают вниз и могут вызвать цепную реакцию.',
 rule_bombs='Бомбы', rule_bombs_d='Бомбы отсчитывают каждый ход. Взорви их до нуля!',
 rule_blitz='Блиц', rule_blitz_d='Поставь фигуру, пока не кончилось время, иначе упадут камни.',
 rules_intro='Смешивай дополнительные правила для новой игры. Сложные правила дают бонусные очки!',
 rules_bonus='Бонус очков: +%1$d%%', play_rules='Играть с этими правилами', back='Назад',
 language='Язык', language_system='Язык телефона', music='Музыка', sounds='Звуки', vibration='Вибрация',
 shake='Тряска экрана', hints='Подсказки обучения', theme='Тема',
 theme_candy='Конфеты', theme_neon='Неон', theme_ocean='Океан', theme_jungle='Джунгли',
 privacy='Настройки конфиденциальности', reset_scores='Сбросить очки', reset_confirm='Сбросить рекорд и статистику?', yes='Да', no='Нет',
 version='Версия %1$s', about_hi='Привет! Я %1$d!',
 about_text='Sudoku Blast объединяет сетку судоку 9×9 и взрывы блоков. Без цифр и стресса: тяни, заполняй, взрывай! Спасибо за игру ♥',
 privacy_policy='Политика конфиденциальности',
)

T['ar'] = dict(
 play='العب', continue_game='متابعة', rules='القواعد', settings='الإعدادات', about='حول', best='الأفضل', score='النقاط',
 new_best='رقم قياسي جديد!', no_space='لا توجد مساحة!', boom='بوم!', play_again='العب مجددًا', menu='القائمة', resume='استئناف',
 restart='إعادة', paused='متوقف مؤقتًا', revive='إحياء', combo='كومبو x%1$d!', streak='سلسلة x%1$d', chain='تفاعل x%1$d!',
 praise_2='رائع!', praise_3='مذهل!', praise_4='لا يصدق!', praise_streak='مشتعل!', perfect='اللوحة نظيفة!',
 time_up='انتهى الوقت!', how_to='اسحب الأشكال إلى اللوحة. املأ صفًا أو عمودًا أو مربع 3×3!',
 secret_found='تم اكتشاف القاعدة السرية!', secret_title_hidden='قاعدة سرية', secret_hint='شيء مميز يمنحك +300. هل تجده؟',
 sr_center='فجّر المربع الأوسط', sr_cross='فجّر صفًا وعمودًا معًا', sr_corner='فجّر مربع الزاوية',
 sr_perfect='نظّف اللوحة كلها', sr_triple='فجّر 3 مرة واحدة', sr_edge='فجّر خط الحافة', sr_color='فجّر خطًا بلون واحد',
 stats_line='الخطوط: %1$d  •  أفضل كومبو: x%2$d', secrets_found='الأسرار: %1$d',
 rule_secret='قاعدة سرية', rule_secret_d='هدف مخفي يتغير كل مرة. اكتشفه واربح +300!',
 rule_living='مكعبات حية', rule_living_d='بعض المكعبات حية: ترمش وتراقبك وتنمو كل 3 حركات.',
 rule_3d='مظهر ثلاثي الأبعاد', rule_3d_d='مكعبات ثلاثية الأبعاد تميل مع هاتفك.',
 rule_gravity='الجاذبية', rule_gravity_d='بعد الانفجار تسقط المكعبات وقد تبدأ تفاعلات متسلسلة.',
 rule_bombs='قنابل', rule_bombs_d='القنابل تعد تنازليًا مع كل حركة. فجّرها قبل الصفر!',
 rule_blitz='سباق الوقت', rule_blitz_d='ضع شكلًا قبل انتهاء الوقت وإلا ستسقط الحجارة.',
 rules_intro='امزج قواعد إضافية للعبة جديدة كليًا. القواعد الصعبة تمنح نقاطًا إضافية!',
 rules_bonus='مكافأة النقاط: +%1$d%%', play_rules='العب بهذه القواعد', back='رجوع',
 language='اللغة', language_system='لغة الهاتف', music='الموسيقى', sounds='الأصوات', vibration='الاهتزاز',
 shake='اهتزاز الشاشة', hints='تلميحات الشرح', theme='السمة',
 theme_candy='حلوى', theme_neon='نيون', theme_ocean='محيط', theme_jungle='غابة',
 privacy='خيارات الخصوصية', reset_scores='إعادة تعيين النقاط', reset_confirm='إعادة تعيين أفضل نتيجة والإحصاءات؟', yes='نعم', no='لا',
 version='الإصدار %1$s', about_hi='مرحبًا! أنا %1$d!',
 about_text='Sudoku Blast يمزج شبكة السودوكو 9×9 مع تفجير المكعبات. بلا أرقام وبلا توتر: اسحب واملأ وفجّر! شكرًا للعب ♥',
 privacy_policy='سياسة الخصوصية',
)

T['hi'] = dict(
 play='खेलें', continue_game='जारी रखें', rules='नियम', settings='सेटिंग्स', about='परिचय', best='सर्वश्रेष्ठ', score='स्कोर',
 new_best='नया रिकॉर्ड!', no_space='जगह खत्म!', boom='धमाका!', play_again='फिर खेलें', menu='मेनू', resume='जारी रखें',
 restart='फिर से शुरू', paused='रुका हुआ', revive='फिर से जिएं', combo='कॉम्बो x%1$d!', streak='लगातार x%1$d', chain='चेन x%1$d!',
 praise_2='बढ़िया!', praise_3='कमाल!', praise_4='अविश्वसनीय!', praise_streak='आग लगा दी!', perfect='बोर्ड साफ!',
 time_up='समय खत्म!', how_to='आकृतियों को बोर्ड पर खींचें। एक पंक्ति, कॉलम या 3×3 बॉक्स भरें!',
 secret_found='गुप्त नियम मिल गया!', secret_title_hidden='गुप्त नियम', secret_hint='कुछ खास करने पर +300 मिलते हैं। ढूंढ पाओगे?',
 sr_center='बीच वाला बॉक्स उड़ाएं', sr_cross='एक पंक्ति और कॉलम साथ में उड़ाएं', sr_corner='कोने का बॉक्स उड़ाएं',
 sr_perfect='पूरा बोर्ड साफ करें', sr_triple='एक साथ 3 उड़ाएं', sr_edge='किनारे की लाइन उड़ाएं', sr_color='एक रंग की लाइन उड़ाएं',
 stats_line='लाइनें: %1$d  •  सर्वश्रेष्ठ कॉम्बो: x%2$d', secrets_found='रहस्य: %1$d',
 rule_secret='गुप्त नियम', rule_secret_d='हर बार बदलने वाला छिपा लक्ष्य। खोजें और +300 पाएं!',
 rule_living='जीवित ब्लॉक', rule_living_d='कुछ ब्लॉक ज़िंदा हैं: पलक झपकाते हैं, आपको देखते हैं और हर 3 चाल में बढ़ते हैं।',
 rule_3d='3D लुक', rule_3d_d='मोटे 3D क्यूब जो फ़ोन के साथ झुकते हैं।',
 rule_gravity='गुरुत्वाकर्षण', rule_gravity_d='धमाके के बाद ब्लॉक नीचे गिरते हैं और चेन रिएक्शन कर सकते हैं।',
 rule_bombs='बम', rule_bombs_d='बम हर चाल में उल्टी गिनती करते हैं। 0 से पहले उड़ाएं!',
 rule_blitz='ब्लिट्ज़', rule_blitz_d='समय खत्म होने से पहले आकृति रखें, वरना पत्थर गिरेंगे।',
 rules_intro='बिल्कुल नए खेल के लिए अतिरिक्त नियम मिलाएं। कठिन नियम बोनस अंक देते हैं!',
 rules_bonus='स्कोर बोनस: +%1$d%%', play_rules='इन नियमों से खेलें', back='वापस',
 language='भाषा', language_system='फ़ोन की भाषा', music='संगीत', sounds='आवाज़ें', vibration='कंपन',
 shake='स्क्रीन हिलना', hints='ट्यूटोरियल संकेत', theme='थीम',
 theme_candy='कैंडी', theme_neon='नियॉन', theme_ocean='समुद्र', theme_jungle='जंगल',
 privacy='गोपनीयता विकल्प', reset_scores='स्कोर रीसेट करें', reset_confirm='सर्वश्रेष्ठ स्कोर और आंकड़े रीसेट करें?', yes='हाँ', no='नहीं',
 version='संस्करण %1$s', about_hi='नमस्ते! मैं %1$d हूँ!',
 about_text='Sudoku Blast 9×9 सुडोकू ग्रिड को ब्लॉक धमाकों से मिलाता है। न अंक, न तनाव: खींचें, भरें और उड़ाएं! खेलने के लिए धन्यवाद ♥',
 privacy_policy='गोपनीयता नीति',
)

T['in'] = dict(
 play='MAIN', continue_game='Lanjutkan', rules='Aturan', settings='Pengaturan', about='Tentang', best='Terbaik', score='Skor',
 new_best='REKOR BARU!', no_space='Tidak ada ruang!', boom='BUM!', play_again='Main lagi', menu='Menu', resume='Lanjut',
 restart='Ulangi', paused='Jeda', revive='Hidup lagi', combo='KOMBO x%1$d!', streak='BERUNTUN x%1$d', chain='BERANTAI x%1$d!',
 praise_2='Hebat!', praise_3='Luar biasa!', praise_4='Tak dipercaya!', praise_streak='Membara!', perfect='PAPAN BERSIH!',
 time_up='Waktu habis!', how_to='Seret bentuk ke papan. Penuhi baris, kolom, atau kotak 3×3!',
 secret_found='ATURAN RAHASIA DITEMUKAN!', secret_title_hidden='Aturan rahasia', secret_hint='Sesuatu yang spesial memberi +300. Bisa menemukannya?',
 sr_center='Ledakkan kotak tengah', sr_cross='Ledakkan baris dan kolom bersamaan', sr_corner='Ledakkan kotak sudut',
 sr_perfect='Bersihkan seluruh papan', sr_triple='Ledakkan 3 sekaligus', sr_edge='Ledakkan garis tepi', sr_color='Ledakkan garis satu warna',
 stats_line='Garis: %1$d  •  Kombo terbaik: x%2$d', secrets_found='Rahasia: %1$d',
 rule_secret='Aturan Rahasia', rule_secret_d='Target tersembunyi yang berganti setiap kali. Temukan untuk +300!',
 rule_living='Balok Hidup', rule_living_d='Beberapa balok hidup: berkedip, menatapmu, dan tumbuh setiap 3 langkah.',
 rule_3d='Tampilan 3D', rule_3d_d='Kubus 3D gemuk yang miring mengikuti ponselmu.',
 rule_gravity='Gravitasi', rule_gravity_d='Setelah ledakan, balok jatuh dan bisa memicu reaksi berantai.',
 rule_bombs='Bom', rule_bombs_d='Bom menghitung mundur setiap langkah. Ledakkan sebelum 0!',
 rule_blitz='Kilat', rule_blitz_d='Letakkan bentuk sebelum waktu habis, atau batu akan jatuh.',
 rules_intro='Campur aturan tambahan untuk permainan baru. Aturan sulit memberi poin bonus!',
 rules_bonus='Bonus skor: +%1$d%%', play_rules='Main dengan aturan ini', back='Kembali',
 language='Bahasa', language_system='Bahasa ponsel', music='Musik', sounds='Suara', vibration='Getar',
 shake='Guncangan layar', hints='Petunjuk tutorial', theme='Tema',
 theme_candy='Permen', theme_neon='Neon', theme_ocean='Samudra', theme_jungle='Rimba',
 privacy='Opsi privasi', reset_scores='Atur ulang skor', reset_confirm='Atur ulang skor terbaik dan statistik?', yes='Ya', no='Tidak',
 version='Versi %1$s', about_hi='Hai! Aku %1$d!',
 about_text='Sudoku Blast memadukan kisi sudoku 9×9 dengan meledakkan balok. Tanpa angka, tanpa stres: seret, isi, dan ledakkan! Terima kasih sudah bermain ♥',
 privacy_policy='Kebijakan privasi',
)

T['ja'] = dict(
 play='プレイ', continue_game='つづきから', rules='ルール', settings='設定', about='このアプリについて', best='ベスト', score='スコア',
 new_best='ハイスコア更新！', no_space='置ける場所がない！', boom='ドカーン！', play_again='もう一度', menu='メニュー', resume='再開',
 restart='やり直す', paused='一時停止', revive='復活', combo='コンボ x%1$d！', streak='連続 x%1$d', chain='連鎖 x%1$d！',
 praise_2='すごい！', praise_3='最高！', praise_4='信じられない！', praise_streak='絶好調！', perfect='オールクリア！',
 time_up='時間切れ！', how_to='ブロックを盤面にドラッグ。行・列・3×3の枠をそろえよう！',
 secret_found='ひみつのルール発見！', secret_title_hidden='ひみつのルール', secret_hint='特別なことをすると+300。見つけられるかな？',
 sr_center='中央の枠を消す', sr_cross='行と列を同時に消す', sr_corner='角の枠を消す',
 sr_perfect='盤面をすべて消す', sr_triple='一度に3つ消す', sr_edge='端のラインを消す', sr_color='同じ色のラインを消す',
 stats_line='ライン: %1$d  •  最高コンボ: x%2$d', secrets_found='ひみつ: %1$d',
 rule_secret='ひみつのルール', rule_secret_d='毎回変わる隠れた目標。見つけると+300！',
 rule_living='生きてるブロック', rule_living_d='まばたきしてこっちを見るブロック。3手ごとに増えていく。',
 rule_3d='3D表示', rule_3d_d='スマホの傾きに合わせて動く、ぷっくり3Dキューブ。',
 rule_gravity='重力', rule_gravity_d='消えた後にブロックが落ちて、連鎖が起こることも。',
 rule_bombs='ばくだん', rule_bombs_d='ばくだんは1手ごとにカウントダウン。0になる前に消そう！',
 rule_blitz='タイムアタック', rule_blitz_d='時間内にブロックを置かないと石が降ってくる。',
 rules_intro='ルールを組み合わせて新しいゲームに。難しいルールはボーナス点！',
 rules_bonus='スコアボーナス: +%1$d%%', play_rules='このルールで遊ぶ', back='戻る',
 language='言語', language_system='端末の言語', music='音楽', sounds='効果音', vibration='バイブ',
 shake='画面のゆれ', hints='チュートリアルのヒント', theme='テーマ',
 theme_candy='キャンディ', theme_neon='ネオン', theme_ocean='オーシャン', theme_jungle='ジャングル',
 privacy='プライバシー設定', reset_scores='スコアをリセット', reset_confirm='ベストスコアと記録をリセットしますか？', yes='はい', no='いいえ',
 version='バージョン %1$s', about_hi='やあ！ぼくは%1$d！',
 about_text='Sudoku Blastは9×9の数独の盤面とブロック消しをミックス。数字なし、ストレスなし：ドラッグして、そろえて、消そう！遊んでくれてありがとう ♥',
 privacy_policy='プライバシーポリシー',
)

T['ko'] = dict(
 play='플레이', continue_game='이어하기', rules='규칙', settings='설정', about='정보', best='최고', score='점수',
 new_best='신기록!', no_space='놓을 곳이 없어요!', boom='쾅!', play_again='다시 하기', menu='메뉴', resume='계속',
 restart='다시 시작', paused='일시정지', revive='부활', combo='콤보 x%1$d!', streak='연속 x%1$d', chain='연쇄 x%1$d!',
 praise_2='훌륭해요!', praise_3='대단해요!', praise_4='믿을 수 없어요!', praise_streak='불타오른다!', perfect='보드 클리어!',
 time_up='시간 종료!', how_to='블록을 보드로 끌어다 놓으세요. 가로줄, 세로줄, 3×3 칸을 채우세요!',
 secret_found='비밀 규칙 발견!', secret_title_hidden='비밀 규칙', secret_hint='특별한 무언가가 +300을 줘요. 찾을 수 있나요?',
 sr_center='가운데 칸 터뜨리기', sr_cross='가로줄과 세로줄 동시에 터뜨리기', sr_corner='모서리 칸 터뜨리기',
 sr_perfect='보드 전체 비우기', sr_triple='한 번에 3개 터뜨리기', sr_edge='가장자리 줄 터뜨리기', sr_color='한 가지 색 줄 터뜨리기',
 stats_line='줄: %1$d  •  최고 콤보: x%2$d', secrets_found='비밀: %1$d',
 rule_secret='비밀 규칙', rule_secret_d='매번 바뀌는 숨겨진 목표. 찾으면 +300!',
 rule_living='살아있는 블록', rule_living_d='일부 블록은 살아있어요: 눈을 깜빡이고, 당신을 보며, 3번마다 자라요.',
 rule_3d='3D 모드', rule_3d_d='휴대폰을 기울이면 따라 움직이는 통통한 3D 큐브.',
 rule_gravity='중력', rule_gravity_d='터진 뒤 블록이 떨어지며 연쇄 반응이 일어날 수 있어요.',
 rule_bombs='폭탄', rule_bombs_d='폭탄은 매 턴 카운트다운해요. 0이 되기 전에 터뜨리세요!',
 rule_blitz='블리츠', rule_blitz_d='시간이 끝나기 전에 블록을 놓지 않으면 돌이 떨어져요.',
 rules_intro='추가 규칙을 섞어 완전히 새로운 게임을 즐기세요. 어려운 규칙은 보너스 점수!',
 rules_bonus='점수 보너스: +%1$d%%', play_rules='이 규칙으로 플레이', back='뒤로',
 language='언어', language_system='휴대폰 언어', music='음악', sounds='효과음', vibration='진동',
 shake='화면 흔들림', hints='튜토리얼 힌트', theme='테마',
 theme_candy='캔디', theme_neon='네온', theme_ocean='바다', theme_jungle='정글',
 privacy='개인정보 옵션', reset_scores='점수 초기화', reset_confirm='최고 점수와 통계를 초기화할까요?', yes='예', no='아니요',
 version='버전 %1$s', about_hi='안녕! 나는 %1$d야!',
 about_text='Sudoku Blast는 9×9 스도쿠 판과 블록 터뜨리기를 섞었어요. 숫자도 스트레스도 없이: 끌고, 채우고, 터뜨리세요! 플레이해 주셔서 감사해요 ♥',
 privacy_policy='개인정보처리방침',
)

T['zh'] = dict(
 play='开始', continue_game='继续游戏', rules='规则', settings='设置', about='关于', best='最高分', score='得分',
 new_best='新纪录！', no_space='没有空间了！', boom='轰！', play_again='再玩一次', menu='菜单', resume='继续',
 restart='重新开始', paused='已暂停', revive='复活', combo='连击 x%1$d！', streak='连续 x%1$d', chain='连锁 x%1$d！',
 praise_2='太棒了！', praise_3='精彩！', praise_4='难以置信！', praise_streak='火力全开！', perfect='全部清空！',
 time_up='时间到！', how_to='把方块拖到棋盘上。填满一行、一列或一个3×3宫格！',
 secret_found='发现秘密规则！', secret_title_hidden='秘密规则', secret_hint='特别的操作可得+300分。你能找到吗？',
 sr_center='消除中间宫格', sr_cross='同时消除一行和一列', sr_corner='消除角落宫格',
 sr_perfect='清空整个棋盘', sr_triple='一次消除3组', sr_edge='消除边缘线', sr_color='消除一条同色线',
 stats_line='消除线：%1$d  •  最佳连击：x%2$d', secrets_found='秘密：%1$d',
 rule_secret='秘密规则', rule_secret_d='每次都会变化的隐藏目标。发现它可得+300！',
 rule_living='活体方块', rule_living_d='有些方块是活的：会眨眼、看着你，每3步长大一次。',
 rule_3d='3D外观', rule_3d_d='随手机倾斜而晃动的圆润3D方块。',
 rule_gravity='重力', rule_gravity_d='消除后方块会下落，可能引发连锁反应。',
 rule_bombs='炸弹', rule_bombs_d='炸弹每步倒数一次。在归零前消除它们！',
 rule_blitz='闪电战', rule_blitz_d='在倒计时结束前放下方块，否则会掉落石块。',
 rules_intro='混合额外规则，玩出全新游戏。困难规则有额外加分！',
 rules_bonus='得分加成：+%1$d%%', play_rules='用这些规则开始', back='返回',
 language='语言', language_system='手机语言', music='音乐', sounds='音效', vibration='振动',
 shake='屏幕震动', hints='教程提示', theme='主题',
 theme_candy='糖果', theme_neon='霓虹', theme_ocean='海洋', theme_jungle='丛林',
 privacy='隐私选项', reset_scores='重置分数', reset_confirm='要重置最高分和统计数据吗？', yes='是', no='否',
 version='版本 %1$s', about_hi='嗨！我是%1$d！',
 about_text='Sudoku Blast 把9×9数独棋盘和方块消除结合在一起。没有数字，没有压力：拖动、填满、消除！感谢游玩 ♥',
 privacy_policy='隐私政策',
)


def esc(s):
    s = s.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')
    s = s.replace('\\', '\\\\').replace("'", "\\'").replace('"', '\\"')
    if s[:1] in '@?':
        s = '\\' + s
    return s


def main():
    for lang, d in T.items():
        missing = [k for k in KEYS if k not in d]
        extra = [k for k in d if k not in KEYS]
        assert not missing, (lang, missing)
        assert not extra, (lang, extra)
        folder = 'values' if lang == 'en' else 'values-' + lang
        os.makedirs(os.path.join(ROOT, folder), exist_ok=True)
        lines = ['<?xml version="1.0" encoding="utf-8"?>', '<resources>']
        if lang == 'en':
            lines.append('    <string name="app_name" translatable="false">Sudoku Blast</string>')
            lines.append('    <string name="developed_by" translatable="false">Developed by Maximasoft</string>')
        for k in KEYS:
            lines.append('    <string name="%s">%s</string>' % (k, esc(d[k])))
        lines.append('</resources>')
        with open(os.path.join(ROOT, folder, 'strings.xml'), 'w', encoding='utf-8') as f:
            f.write('\n'.join(lines) + '\n')
    print('wrote', len(T), 'languages')


if __name__ == '__main__':
    main()
