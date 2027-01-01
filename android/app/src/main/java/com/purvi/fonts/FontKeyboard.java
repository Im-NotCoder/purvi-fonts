package com.purvi.fonts;

import android.graphics.Canvas;
import android.view.inputmethod.InputMethodSubtype;
import android.view.inputmethod.InputMethodInfo;
import android.provider.Settings;
import android.os.Build;
import android.text.TextUtils;
import android.media.AudioManager;
import android.content.ClipboardManager;
import android.content.ClipDescription;
import android.content.ClipData;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Scanner;

public class FontKeyboard extends InputMethodService {
    private JSONArray fonts = new JSONArray();
    private int font = -1;
    private int shift = 0;
    private int page = 0;
    private boolean password = false, emoji = false, symbolPanel = false, themes = false, resizing = false, settings = false, clipboard = false;
    private boolean sound = false, vibrate = true;
    private ClipboardManager clips;
    private boolean switcher = false, kaomoji = false, selecting = false, confirmClear = false;
    private final ArrayList<String> chosen = new ArrayList<>();
    private static final String[] KAOMOJI_NAMES = {"Classic", "Smiling", "Love", "Hugging", "Flexing", "Animals", "Surprise", "Dancing", "Struggling", "Table Flip", "Disapproval", "Crying", "Nervous", "Pointers"};
    private static final String[][] KAOMOJI = {
        {":-)", ":^)", "^_^", "(^^)", ":,-)", "8-)", "B-)", "o:-)", ":-D", "}:-)", ";)", ";-)", ":-*", ":-P", ":-!", ":-$", ":-X", ":-|", ":-\\", ":-[", ":-(", ":'(", "(TT)", "=_=", "(+_+)", ">.<", "(*_*)", "O_o", "*\\0\u002F*", ":0", "=-O", ":-O"},
        {"(•‿•)", "(・∀・)", "◉‿◉", "｡◕‿◕｡", "(.❛ ᴗ ❛.)", "(θ‿θ)", "ʘ‿ʘ", "(✷‿✷)", "(◔‿◔)", "(◕ᴗ◕✿)", "(ʘᴗʘ✿)", "(人 •͈ᴗ•͈)", "(◍•ᴗ•◍)", "( ╹▽╹ )", "(≧▽≦)", "(☆▽☆)", "(✯ᴗ✯)", "ಡ ͜ ʖ ಡ", "(ㆁωㆁ)", "<(￣︶￣)>", "(*´ω｀*)", "( ꈍᴗꈍ)", "(✿^‿^)", "^_________^", "(◡ ω ◡)", "( ´◡‿ゝ◡`)", "(｡•̀ᴗ-)✧", "(◠‿◕)", "(◠‿・)—☆", "✧◝(⁰▿⁰)◜✧", "(人*´∀｀)｡*ﾟ+", "(ﾉ◕ヮ◕)ﾉ*.✧"},
        {"(●♡∀♡)", "(๑♡⌓♡๑)", "(｡♡‿♡｡)", "(✿ ♡‿♡)", "(◍•ᴗ•◍)❤", "( ◜‿◝ )♡", "(｡･ω･｡)ﾉ♡", "(•ө•)♡", "(♡ω♡ ) ~♪", "꒰⑅ᵕ༚ᵕ꒱˖♡", "♡˖꒰ᵕ༚ᵕ⑅꒱", "♡(ӦｖӦ｡)", "ෆ╹ .̮ ╹ෆ", "(´∩｡• ᵕ •｡∩`)♡", "(> ਊ <)♡", "♥╣[-_-]╠♥", "(灬º‿º灬)♡", "(｡・/\u002Fε/\u002F・｡)", "(〃ﾟ3ﾟ〃)", "(´ε｀ )", "( ˘ ³˘)♥", "(~￣³￣)~", "(◕દ◕)", "(ʃƪ＾3＾）", "(*＾3＾)/～♡", "(っ˘з(˘⌣˘ )", "(●’3)♡", "(ε`●)", "(๑˙❥˙๑)", "(/^-^(^ ^*)/", "( ˶ ❛ ꁞ ❛ ˶ )", "(*˘︶˘*).｡*♡", "(◍•ᴗ•◍)✧*。"},
        {"⊂((・▽・))⊃", "(づ｡◕‿‿◕｡)づ", "༼ つ ◕‿◕ ༽つ", "(づ￣ ³￣)づ", "(⊃｡•́‿•̀｡)⊃", "ʕっ•ᴥ•ʔっ", "(o´･_･)っ", "(⊃ • ʖ̫ • )⊃", "(つ≧▽≦)つ", "(つ✧ω✧)つ", "(っ.❛ ᴗ ❛.)っ", "～(つˆДˆ)つ｡☆", "ლ(´ ❥ `ლ)", "⊂(•‿•⊂ )*.✧", "⊂(´･◡･⊂ )∘˚˳°", "⊂(･ω･*⊂)", "⊂(・﹏・⊂)", "⊂(・▽・⊂)", "⊂(◉‿◉)つ", "o((*^▽^*))o", "╰(*´︶`*)╯", "╰(＾3＾)╯", "╰(⸝⸝⸝´꒳`⸝⸝⸝)╯", "♡(˃͈ દ ˂͈ ༶ )", "ヾ(˙❥˙)ﾉ", "＼(^o^)／", "ლ(・﹏・ლ)", "ლ(◕ω◕ლ)", "(/･ω･(-ω-)(･ω･)つ⊂(･ω･)", "( T_T)＼(^-^ )", "(･–･) \\(･◡･)/"},
        {"ᕙ(⇀‸↼‶)ᕗ", "ᕙ(＠°▽°＠)ᕗ", "ᕙ( • ‿ • )ᕗ", "୧(﹒︠ᴗ﹒︡)୨", "ᕙ ( ° ~͜ʖ~ ° ) ᕗ", "ᕙ( ͡◉ ͜ ʖ ͡◉)ᕗ", "୧(＾ 〰 ＾)୨", "ᕙ( ¤ 〰 ¤ )ᕗ", "ᕙ( ~ . ~ )ᕗ", "ᕙ( : ˘ ∧ ˘ : )ᕗ", "ᕙ[･۝･]ᕗ", "ᕦ( ⊡ 益 ⊡ )ᕤ", "ᕙ(ಠ ਊ ಠ)ᕗ", "ᕙ(☉ਊ☉)ᕗ", "୧( ಠ Д ಠ )୨", "ᕦ⊙෴⊙ᕤ", "ᕦ(ò_óˇ)ᕤ", "ᕦ(ಠ_ಠ)ᕤ", "ᕦ[ ◑ □ ◑ ]ᕤ", "ᕦ༼ ~ •́ ₒ •̀ ~ ༽ᕤ", "୧( ˵ ° ~ ° ˵ )୨", "୧| ͡ᵔ ﹏ ͡ᵔ |୨", "ᕙ ( ° ~ ° ~ )( ͝° ͜ʖ͡°)ᕤ", "ᕙ( ͡° ͜ʖ ͡°)ᕗ", "ᕙ(͡°‿ ͡°)ᕗ", "ᕦ༼ຈل͜ຈ༽ᕤ", "༼ᕗຈل͜ຈ༽ᕗ", "ᕙ༼◕ ᴥ ◕༽ᕗ", "ᕦʕ •ᴥ•ʔᕤ", "ᕦᶘ ᵒ㉨ᵒᶅᕤ", "ᕦ༼✩ل͜✩༽ᕤ"},
        {"V●ᴥ●V", "▼・ᴥ・▼", "U ´꓃ ` U", "(◠ᴥ◕ʋ)", "U^ｪ^U", "( ͡°ᴥ ͡° ʋ)", "◖⚆ᴥ⚆◗", "/ᐠ｡ꞈ｡ᐟ\\", "ฅ^•ﻌ•^ฅ", "(=^･ｪ･^=)", "(=｀ェ´=)", "(￣(ｴ)￣)ﾉ", "(*￣(ｴ)￣*)", "(≧(ｴ)≦ )", "(´(ｪ)｀）", "(・(ｪ)・）", "ʕ º ᴥ ºʔ", "ʕ·ᴥ·ʔ", "ʕ ꈍᴥꈍʔ", "ʕ´•ᴥ•`ʔ", "(✪㉨✪)", "(◕ᴥ◕)", "(ᵔᴥᵔ)", "Ꮚ˘ ꈊ ˘ Ꮚ", "(´・(oo)・｀)", "(^.^)ﾉ～>` )～～～…", "ᘛ⁐̤ᕐᐷ", "くコ:彡", "-ᄒᴥᄒ-/╲/\\╭(•‿•)╮/\\╱\\", "Ƹ̵̡Ӝ̵̨̄Ʒ"},
        {"(･o･;)", "(・o・)", "(゜o゜;", "w(°ｏ°)w", "(☉｡☉)!", "(@_@)", "ヽ((◎д◎))ゝ", "＼(°o°)／", "ヽ(｡◕o◕｡)ﾉ.", "＼(◎o◎)／", "ヾ(*’Ｏ’*)/", "✧\\(>o<)ﾉ✧", "(ﾉ*0*)ﾉ", "ヽ༼⁰o⁰；༽ノ", "⋋✿ ⁰ o ⁰ ✿⋌", "щ(゜ロ゜щ)", "(ﾉﾟ0ﾟ)ﾉ~", "ლ(^o^ლ)", "(ﾟοﾟ人))", "⊙.☉", "(⑉⊙ȏ⊙)", "(ʘᗩʘ’)", "(‘◉⌓◉’)", "⁄(⁄ ⁄•⁄-⁄•⁄ ⁄)⁄", "(｡☬０☬｡)", "(´⊙ω⊙`)！", "(((;ꏿ_ꏿ;)))", "(●__●)", "(✿☉｡☉)", "(>0<；)", "༼⁰o⁰；༽", "(╬⁽⁽ ⁰ ⁾⁾ Д ⁽⁽ ⁰ ⁾⁾)"},
        {"♪～(´ε｀ )", "(＾3＾♪", "┌(・。・)┘♪", "♪ヽ(･ˇ∀ˇ･ゞ)", "⁽⁽◝( •௰• )◜⁾⁾", "₍₍◞( •௰• )◟₎₎", "⁽⁽ଘ( ˊᵕˋ )ଓ⁾⁾", "₍₍ ◝(　ﾟ∀ ﾟ )◟ ⁾⁾", "\\(ϋ)/♩", "♪┌|∵|┘♪", "└|∵|┐♪", "♪ \\(^ω^\\ )( /^ω^)/♪♪", "(＾∇＾)ﾉ♪", "ヾ( ͝° ͜ʖ͡°)ノ♪", "\\(๑╹◡╹๑)ﾉ♬", "(*ﾉ・ω・)ﾉ♫", "┌|o^▽^o|┘♪", "┏(＾0＾)┛", "┌(★ｏ☆)┘", "(｢`･ω･)｢♪", "(┌・。・)┌ヘ(￣ω￣ヘ)", "ƪ(‾.‾“)┐", "ƪ(˘⌣˘)ʃ", "(ノ^_^)ノ", "＼(ﾟｰﾟ＼)", "ヾ(･ω･*)ﾉ", "(~‾▿‾)~", "〜(꒪꒳꒪)〜", "ヽ(*ﾟｰﾟ*)ﾉ"},
        {"¯\\_(ツ)_/¯", "¯\\_༼ •́ ͜ʖ •̀ ༽_/¯", "¯\\_( ͡° ͜ʖ ͡°)_/¯", "¯\\(°_o)/¯", "┐( ∵ )┌", "¯\\_༼ᴼل͜ᴼ༽_/¯", "╮(. ❛ ᴗ ❛.)╭", "乁༼☯‿☯✿༽ㄏ", "¯\\(◉‿◉)/¯", "¯\\_ʘ‿ʘ_/¯", "¯\\_༼ ಥ ‿ ಥ ༽_/¯", "╮(＾▽＾)╭", "乁[ ◕ ᴥ ◕ ]ㄏ", "乁[ᓀ˵▾˵ᓂ]ㄏ", "┐(´(エ)｀)┌", "┐( ˘_˘)┌", "┐(´ー｀)┌", "╮(╯_╰)╭", "¯\\_(⊙_ʖ⊙)_/¯", "乁( ⁰͡ Ĺ̯ ⁰͡ ) ㄏ", "¯\\_( ͠° ͟ʖ °͠ )_/¯", "乁( •_• )ㄏ", "乁| ･ 〰 ･ |ㄏ", "┐(‘～`;)┌", "┐(￣ヘ￣)┌", "┐(´д`)┌", "乁( . ര ʖ̯ ര . )ㄏ", "乁 ˘ o ˘ ㄏ", "¯\\_〳 •̀ o •́ 〵_/¯", "¯\\_(☯෴☯)_/¯", "乁║ ˙ 益 ˙ ║ㄏ"},
        {"(╯°□°）╯︵ ┻━┻", "(ノ｀Д´)ノ彡┻━┻", "(┛◉Д◉)┛彡┻━┻", "(ﾉ≧∇≦)ﾉ ﾐ ┻━┻", "(ノಠ益ಠ)ノ彡┻━┻", "(╯ರ ~ ರ)╯︵ ┻━┻", "(┛ಸ_ಸ)┛彡┻━┻", "(ﾉ´･ω･)ﾉ ﾐ ┻━┻", "(ノಥ,_｣ಥ)ノ彡┻━┻", "(┛✧Д✧))┛彡┻━┻", "┻┻︵¯\\(ツ)/¯︵┻┻", "┻┻︵ヽ(`Д´)ﾉ︵┻┻", "(/¯◡ ‿ ◡)/¯ ~ ┻━┻", "(ノ｀⌒´)ノ┫：・┻┻", "(ﾉ°_o)ﾉ⌒┫ ┻ ┣ ┳", "┻━┻ミ＼(≧ﾛ≦＼)", "┻━┻︵└(՞▽՞ └)", "┻━┻︵└(´_｀└)", "┻━┻ ヘ╰( •̀ε•́ ╰)", "─=≡Σ(╯°□°)╯︵┻┻", "(ノ•̀ o •́ )ノ ~ ┻━┻", "(-_- )ﾉ⌒┫ ┻ ┣ ┳", "(ノ￣皿￣)ノ ⌒== ┫", "(┛❍ᴥ❍)┛彡┻━┻", "(ノT＿T)ノ ＾┻━┻", "ʕノ•ᴥ•ʔノ ︵ ┻━┻", "┬─┬ノ( ͡° ͜ʖ ͡°ノ)┬─┬", "┬─┬ノ(ಠ_ಠノ)┬─┬", "┬─┬ノ( º _ ºノ)┬──┬", "◡ﾉ(° -°ﾉ)", "(ヘ･_･)ヘ┳━┳", "┬──┬ ¯\\_(ツ)"},
        {"ಠ_ಠ", "ಠ_ʖಠ", "ಠ︵ಠ", "ಠ ೧ ಠ", "ಠಗಠ", "ಠ,_｣ಠ", "ಠωಠ", "ಠ ͜ʖ ಠ", "ಠ◡ಠ", "ಠ∀ಠ", "ಠ﹏ಠ", "ಠ‿ಠ", "ಠ益ಠ", "ಠᴥಠ", "ʕಠ_ಠʔ", "Σ(ಠ_ಠ)", "(ಠ_ಠ)>⌐■-■", "(⌐■-■)", "[̲̅$̲̅(̲̅ ͡ಠ_ಠ)̲̅$̲̅]", "ಠ ل͟ ಠ", "(ノಠ益ಠ)ノ", "(ಠ_ಠ)━☆ﾟ.*･｡ﾟ", "¯\\_ಠ_ಠ_/¯", "ರ_ರ", "ರ╭╮ರ", "(눈‸눈)", "(ب_ب)", "ತ_ತ", "ತ_ʖತ", "ಠಿ_ಠಿ", "ಠಿヮಠ"},
        {"•́ ‿ ,•̀", "ಥ‿ಥ", "ʕ´• ᴥ•̥`ʔ", "༎ຶ‿༎ຶ", "( ；∀；)", "(´；ω；｀)", "(･ัω･ั)", "(╯︵╰,)", "Ó╭╮Ò", "(っ˘̩╭╮˘̩)っ", "( ･ั﹏･ั)", "(｡ŏ﹏ŏ)", "(๑´•.̫ • `๑)", "(´ . .̫ . `)", "(｡•́︿•̀｡)", "(｡ﾉω＼｡)", "ಥ╭╮ಥ", "(ᗒᗩᗕ)", "( ≧Д≦)", ".·´¯`(>▂<)´¯`·.", "( ⚈̥̥̥̥̥́⌢⚈̥̥̥̥̥̀)", "ಥ_ಥ", "(´;︵;`)", "༼;´༎ຶ ۝ ༎ຶ༽", "(༎ຶ ෴ ༎ຶ)", "( ꈨຶ ˙̫̮ ꈨຶ )", "(〒﹏〒)", "(个_个)", "(╥﹏╥)", "(-̩̩̩-̩̩̩-̩̩̩-̩̩̩-̩̩̩___-̩̩̩-̩̩̩-̩̩̩-̩̩̩-̩̩̩)", "(´°̥̥̥̥̥̥̥̥ω°̥̥̥̥̥̥̥̥｀)"},
        {"(๑•﹏•)", "⊙﹏⊙", "╏ ” ⊚ ͟ʖ ⊚ ” ╏", "(╬☉д⊙)⊰⊹ฺ", "ヘ（。□°）ヘ", "(⊙_◎)ミ●﹏☉ミ", "(●´⌓`●)", "(*﹏*;)", "(＠_＠;)", "(ꏿ﹏ꏿ;)", "(;ŏ﹏ŏ)", "(• ▽ •;)", "(˘･_･˘)", "(*・～・*)", "(・_・;)", "(;;;・_・)", "(・–・;)ゞ", "(^～^;)ゞ", "(￣ヘ￣;)", "(٥↼_↼)", "(ー_ー゛)", "(─.─||）", "(-_-;)", "(-_-メ)", "(-_-;)・・・", "(´-﹏-`；)", "(~_~メ)", "(~_~;)", "(ʘ言ʘ╬)", "(^_^メ)", "(；^ω^）"},
        {"┗(•ˇ_ˇ•)―→", "(☞ ಠ_ಠ)☞", "(☞ﾟ∀ﾟ)☞", "☞￣ᴥ￣☞", "→(° ۝ °)┗", "→_→", "←_←", "⟵(o_O)", "⟵(๑¯◡¯๑)", "ԅ( ͒ ۝ ͒ )ᕤ", "☜ (↼_↼)", "｡.ﾟ+ ⟵(｡･ω･)", "←(>▽<)ﾉ", "←(*꒪ヮ꒪*)", "(☞^o^) ☞", "(╭☞•́⍛•̀)╭☞", "〈(•ˇ‿ˇ•)-→", "(?・・)σ", "(☉｡☉)!→", "(ﾉﾟ0ﾟ)ﾉ→", "(´⊙ω⊙`)→", "(☞ﾟヮﾟ)☞", "(☞ ͡° ͜ʖ ͡°)☞", "´◔‿ゝ◔`)━☞", "( ՞ਊ ՞）→", "(　･ω･)☞", "(*❛‿❛)→", "╰( ･ ᗜ ･ )➝", "(✧Д✧)→", "(｡◕‿◕｡)➜", "<(￣︶￣)↗", "*･゜ﾟ(^O^)↝"}
    };
    private static final String[] EMOJI_NAMES = {"Smileys", "People", "Hearts", "Animals And Nature", "Food And Drink", "Activities", "Travel And Places", "Objects", "Signs", "Flags"};
    private static final String[] SYMBOL_NAMES = {"Stars And Flowers", "Signs And Weather", "Games", "Music", "Arrows", "Shapes", "Math", "Brackets And Numbers", "Technical", "Alchemy", "Objects", "Others"};
    private final ClipboardManager.OnPrimaryClipChangedListener clipListener = this::saveClip;
    private int theme = 0;
    private float scale = 1f;
    private static final String[] THEME_NAMES = {"Purple", "Light", "Black", "Pink", "Ocean", "Sunset"};
    private static final int[][] THEMES = {
        {0xFF120F1F, 0xFF2A2344, 0xFF7C3AED, 0xFFFFFFFF},
        {0xFFECEAF4, 0xFFFFFFFF, 0xFFC4B5FD, 0xFF1B1630},
        {0xFF000000, 0xFF1C1C1E, 0xFF3A3A3C, 0xFFFFFFFF},
        {0xFF2A0F1E, 0xFF5B1F40, 0xFFEC4899, 0xFFFFFFFF},
        {0xFF08202E, 0xFF12394F, 0xFF0EA5E9, 0xFFFFFFFF},
        {0xFF24120A, 0xFF4A2413, 0xFFF97316, 0xFFFFFFFF}
    };
    private static final String[] TABS = {"😀", "👋", "❤", "🐶", "🍕", "⚽", "🚗", "💡", "🔣", "🏁"};
    private static final String[] EMOJIS = {
        "☹️ ☺️ 👹 👺 👻 👽 👾 👿 💀 💩 😀 😁 😂 😃 😄 😅 😆 😇 😈 😉 😊 😋 😌 😍 😎 😏 😐 😑 😒 😓 😔 😕 😖 😗 😘 😙 😚 😛 😜 😝 😞 😟 😠 😡 😢 😣 😤 😥 😦 😧 😨 😩 😪 😫 😬 😭 😮 😯 😰 😱 😲 😳 😴 😵 😶 😷 😸 😹 😺 😻 😼 😽 😾 😿 🙀 🙁 🙂 🙃 🙄 🤐 🤑 🤒 🤓 🤔 🤕 🤖 🤗 🤠 🤡 🤢 🤣 🤤 🤥 🤦 🤧 🤨 🤩 🤪 🤫 🤬 🤭 🤮 🤯 🥰 🥱 🥲 🥳 🥴 🥵 🥶 🥷 🥸 🥹 🥺 🫠 🫡 🫢 🫣 🫤 🫥 🫦 🫧 🫨 😮‍💨 😵‍💫 😶‍🌫️",
        "☝️ ⛹️ ✊ ✋ ✌️ ✍️ 🎅 🏃 🏄 🏊 🏋️ 🏌️ 👀 👁️ 👂 👃 👄 👅 👆 👇 👈 👉 👊 👋 👌 👍 👎 👏 👐 👑 👒 👓 👔 👕 👖 👗 👘 👙 👚 👛 👜 👝 👞 👟 👠 👡 👢 👣 👤 👥 👦 👧 👨 👩 👪 👫 👬 👭 👮 👯 👰 👱 👲 👳 👴 👵 👶 👷 👸 👼 💁 💂 💃 💄 💅 💆 💇 🕴️ 🕵️ 🕺 🖐️ 🖕 🖖 🙅 🙆 🙇 🙈 🙉 🙊 🙋 🙌 🙍 🙎 🙏 🚶 🤌 🤏 🤘 🤙 🤚 🤛 🤜 🤝 🤞 🤟 🤰 🤱 🤲 🤳 🤴 🤵 🤶 🤷 🤸 🤹 🤺 🤼 🤽 🤾 🦵 🦶 🦷 🦸 🦹 🦺 🦻 🧍 🧎 🧏 🧐 🧑 🧒 🧓 🧔 🧕 🧖 🧗 🧘 🧙 🧚 🧛 🧜 🧝 🧞 🧟 🧠 🫀 🫁 🫂 🫃 🫄 🫅 🫰 🫱 🫲 🫳 🫴 🫵 🫶 🫷 🫸 👨‍⚕️ 👩‍⚕️ 👨‍🎓 👩‍🎓 👨‍🏫 👩‍🏫 👨‍⚖️ 👩‍⚖️ 👨‍🌾 👩‍🌾 👨‍🍳 👩‍🍳 👨‍🔧 👩‍🔧 👨‍🏭 👩‍🏭 👨‍💼 👩‍💼 👨‍🔬 👩‍🔬 👨‍💻 👩‍💻 👨‍🎤 👩‍🎤 👨‍🎨 👩‍🎨 👨‍✈️ 👩‍✈️ 👨‍🚀 👩‍🚀 👨‍🚒 👩‍🚒",
        "❣️ ❤️ 💋 💌 💓 💔 💕 💖 💗 💘 💙 💚 💛 💜 💝 💞 💟 💯 🖤 🤍 🤎 🧡 🩵 🩶 🩷 ❤️‍🔥 ❤️‍🩹",
        "🌰 🌱 🌲 🌳 🌴 🌵 🌶️ 🌷 🌸 🌹 🌺 🌻 🌼 🌽 🌾 🌿 🍀 🍁 🍂 🍃 🍄 🐀 🐁 🐂 🐃 🐄 🐅 🐆 🐇 🐈 🐉 🐊 🐋 🐌 🐍 🐎 🐏 🐐 🐑 🐒 🐓 🐔 🐕 🐖 🐗 🐘 🐙 🐚 🐛 🐜 🐝 🐞 🐟 🐠 🐡 🐢 🐣 🐤 🐥 🐦 🐧 🐨 🐩 🐪 🐫 🐬 🐭 🐮 🐯 🐰 🐱 🐲 🐳 🐴 🐵 🐶 🐷 🐸 🐹 🐺 🐻 🐼 🐽 🐾 🐿️ 💐 🕊️ 🕷️ 🕸️ 🥀 🦀 🦁 🦂 🦃 🦄 🦅 🦆 🦇 🦈 🦉 🦊 🦋 🦌 🦍 🦎 🦏 🦐 🦑 🦒 🦓 🦔 🦕 🦖 🦗 🦘 🦙 🦚 🦛 🦜 🦝 🦞 🦟 🦠 🦡 🦢 🦣 🦤 🦥 🦦 🦧 🦨 🦩 🦪 🦫 🦬 🦭 🦮 🪰 🪱 🪲 🪳 🪴 🪵 🪶 🪷 🪸 🪹 🪺 🪻 🪼 🪽 🪿 🫎 🫏 🐈‍⬛ 🐕‍🦺 🐻‍❄️",
        "☕ 🌭 🌮 🌯 🍅 🍆 🍇 🍈 🍉 🍊 🍋 🍌 🍍 🍎 🍏 🍐 🍑 🍒 🍓 🍔 🍕 🍖 🍗 🍘 🍙 🍚 🍛 🍜 🍝 🍞 🍟 🍠 🍡 🍢 🍣 🍤 🍥 🍦 🍧 🍨 🍩 🍪 🍫 🍬 🍭 🍮 🍯 🍰 🍱 🍲 🍳 🍴 🍵 🍶 🍷 🍸 🍹 🍺 🍻 🍼 🍽️ 🍾 🍿 🥂 🥃 🥐 🥑 🥒 🥓 🥔 🥕 🥖 🥗 🥘 🥙 🥚 🥛 🥜 🥝 🥞 🥟 🥠 🥡 🥢 🥣 🥤 🥥 🥦 🥧 🥨 🥩 🥪 🥫 🥬 🥭 🥮 🥯 🧀 🧁 🧂 🧃 🧄 🧅 🧆 🧇 🧈 🧉 🧊 🧋 🫐 🫑 🫒 🫓 🫔 🫕 🫖 🫗 🫘 🫙 🫚 🫛",
        "⚽ ⚾ 🎀 🎁 🎂 🎃 🎄 🎆 🎇 🎈 🎉 🎊 🎋 🎌 🎍 🎎 🎏 🎐 🎑 🎒 🎓 🎖️ 🎗️ 🎙️ 🎚️ 🎛️ 🎞️ 🎟️ 🎠 🎡 🎢 🎣 🎤 🎥 🎦 🎧 🎨 🎩 🎪 🎫 🎬 🎭 🎮 🎯 🎰 🎱 🎲 🎳 🎴 🎵 🎶 🎷 🎸 🎹 🎺 🎻 🎼 🎽 🎾 🎿 🏀 🏁 🏂 🏅 🏆 🏇 🏈 🏉 🏍️ 🏎️ 🏏 🏐 🏑 🏒 🏓 🏸 🏹 🤿 🥁 🥄 🥅 🥇 🥈 🥉 🥊 🥋 🥌 🥍 🥎 🥏 🪀 🪁 🪂 🪃 🪄 🪅 🪆 🪇 🪈",
        "☀️ ☁️ ☂️ ☃️ ☄️ ⛄ ⛅ ⛈️ ⛩️ ⛪ ⛰️ ⛱️ ⛲ ⛳ ⛴️ ⛵ ⛷️ ⛸️ ⛺ ⛽ ✈️ ❄️ ⭐ 🌀 🌁 🌂 🌃 🌄 🌅 🌆 🌇 🌈 🌉 🌊 🌋 🌌 🌍 🌎 🌏 🌐 🌑 🌒 🌓 🌔 🌕 🌖 🌗 🌘 🌙 🌚 🌛 🌜 🌝 🌞 🌟 🌠 🌡️ 🌤️ 🌥️ 🌦️ 🌧️ 🌨️ 🌩️ 🌪️ 🌫️ 🌬️ 🏔️ 🏕️ 🏖️ 🏗️ 🏘️ 🏙️ 🏚️ 🏛️ 🏜️ 🏝️ 🏞️ 🏟️ 🏠 🏡 🏢 🏣 🏤 🏥 🏦 🏧 🏨 🏩 🏪 🏫 🏬 🏭 🏮 🏯 🏰 🗺️ 🗻 🗼 🗽 🗾 🗿 🚀 🚁 🚂 🚃 🚄 🚅 🚆 🚇 🚈 🚉 🚊 🚋 🚌 🚍 🚎 🚏 🚐 🚑 🚒 🚓 🚔 🚕 🚖 🚗 🚘 🚙 🚚 🚛 🚜 🚝 🚞 🚟 🚠 🚡 🚢 🚣 🚤 🚥 🚦 🚧 🚨 🚩 🚪 🚫 🚬 🚭 🚮 🚯 🚰 🚱 🚲 🚳 🚴 🚵 🚷 🚸 🚹 🚺 🚻 🚼 🚽 🚾 🚿 🛀 🛁 🛂 🛃 🛄 🛅 🛋️ 🛌 🛍️ 🛎️ 🛏️ 🛐 🛑 🛒 🛕 🛖 🛗 🛜 🛝 🛞 🛟 🛠️ 🛡️ 🛢️ 🛣️ 🛤️ 🛥️ 🛩️ 🛫 🛬 🛰️ 🛳️ 🛴 🛵 🛶 🛷 🛸 🛹 🛺 🛻 🛼",
        "💈 💉 💊 💍 💎 💏 💑 💒 💠 💡 💢 💣 💤 💥 💦 💧 💨 💪 💫 💬 💭 💮 💰 💱 💲 💳 💴 💵 💶 💷 💸 💹 💺 💻 💼 💽 💾 💿 📀 📁 📂 📃 📄 📅 📆 📇 📈 📉 📊 📋 📌 📍 📎 📏 📐 📑 📒 📓 📔 📕 📖 📗 📘 📙 📚 📛 📜 📝 📞 📟 📠 📡 📢 📣 📤 📥 📦 📧 📨 📩 📪 📫 📬 📭 📮 📯 📰 📱 📲 📳 📴 📵 📶 📷 📸 📹 📺 📻 📼 📽️ 📿 🔀 🔁 🔂 🔃 🔄 🔅 🔆 🔇 🔈 🔉 🔊 🔋 🔌 🔍 🔎 🔏 🔐 🔑 🔒 🔓 🔔 🔕 🔖 🔗 🔘 🔙 🔚 🔛 🔜 🔝 🔞 🔟 🔠 🔡 🔢 🔣 🔤 🔥 🔦 🔧 🔨 🔩 🔪 🔫 🔬 🔭 🔮 🔯 🔰 🔱 🔲 🔳 🔴 🔵 🔶 🔷 🔸 🔹 🔺 🔻 🔼 🔽 🕉️ 🕋 🕌 🕍 🕎 🕐 🕑 🕒 🕓 🕔 🕕 🕖 🕗 🕘 🕙 🕚 🕛 🕜 🕝 🕞 🕟 🕠 🕡 🕢 🕣 🕤 🕥 🕦 🕧 🕯️ 🕰️ 🕳️ 🕶️ 🕹️ 🖇️ 🖊️ 🖋️ 🖌️ 🖍️ 🖥️ 🖨️ 🖱️ 🖲️ 🖼️ 🗂️ 🗃️ 🗄️ 🗑️ 🗒️ 🗓️ 🗜️ 🗝️ 🗞️ 🗡️ 🗣️ 🗨️ 🗯️ 🗳️ 🥻 🥼 🥽 🥾 🥿 🦯 🦴 🦼 🦽 🦾 🦿 🧌 🧢 🧣 🧤 🧥 🧦 🧧 🧨 🧩 🧪 🧫 🧬 🧭 🧮 🧯 🧰 🧱 🧲 🧳 🧴 🧵 🧶 🧷 🧸 🧹 🧺 🧻 🧼 🧽 🧾 🧿 🩰 🩱 🩲 🩳 🩴 🩸 🩹 🩺 🩻 🩼 🪐 🪑 🪒 🪓 🪔 🪕 🪖 🪗 🪘 🪙 🪚 🪛 🪜 🪝 🪞 🪟 🪠 🪡 🪢 🪣 🪤 🪥 🪦 🪧 🪨 🪩 🪪 🪫 🪬 🪭 🪮 🪯",
        "‼️ ⁉️ ™️ ℹ️ ↔️ ↕️ ↖️ ↗️ ↘️ ↙️ ↩️ ↪️ ⌚ ⌛ ⌨️ ⏏️ ⏩ ⏪ ⏫ ⏬ ⏭️ ⏮️ ⏯️ ⏰ ⏱️ ⏲️ ⏳ ⏸️ ⏹️ ⏺️ Ⓜ️ ▪️ ▫️ ▶️ ◀️ ◻️ ◼️ ◽ ◾ ☎️ ☑️ ☔ ☘️ ☠️ ☢️ ☣️ ☦️ ☪️ ☮️ ☯️ ☸️ ♀️ ♂️ ♈ ♉ ♊ ♋ ♌ ♍ ♎ ♏ ♐ ♑ ♒ ♓ ♟️ ♠️ ♣️ ♥️ ♦️ ♨️ ♻️ ♾️ ♿ ⚒️ ⚓ ⚔️ ⚕️ ⚖️ ⚗️ ⚙️ ⚛️ ⚜️ ⚠️ ⚡ ⚧️ ⚪ ⚫ ⚰️ ⚱️ ⛎ ⛏️ ⛑️ ⛓️ ⛔ ✂️ ✅ ✉️ ✏️ ✒️ ✔️ ✖️ ✝️ ✡️ ✨ ✳️ ✴️ ❇️ ❌ ❎ ❓ ❔ ❕ ❗ ➕ ➖ ➗ ➡️ ➰ ➿ ⤴️ ⤵️ ⬅️ ⬆️ ⬇️ ⬛ ⬜ ⭕ 〰️ 〽️ ㊗️ ㊙️ 🀄 🃏 🅰️ 🅱️ 🅾️ 🅿️ 🆎 🆑 🆒 🆓 🆔 🆕 🆖 🆗 🆘 🆙 🆚 🈁 🈂️ 🈚 🈯 🈲 🈳 🈴 🈵 🈶 🈷️ 🈸 🈹 🈺 🉐 🉑 🏳️ 🏴 🏵️ 🏷️ 🏺 🟠 🟡 🟢 🟣 🟤 🟥 🟦 🟧 🟨 🟩 🟪 🟫 🟰",
        "🏁 🚩 🎌 🏴 🏳️ 🏳️‍🌈 🏴‍☠️ 🇦🇩 🇦🇪 🇦🇫 🇦🇬 🇦🇮 🇦🇱 🇦🇲 🇦🇴 🇦🇶 🇦🇷 🇦🇸 🇦🇹 🇦🇺 🇦🇼 🇦🇽 🇦🇿 🇧🇦 🇧🇧 🇧🇩 🇧🇪 🇧🇫 🇧🇬 🇧🇭 🇧🇮 🇧🇯 🇧🇱 🇧🇲 🇧🇳 🇧🇴 🇧🇶 🇧🇷 🇧🇸 🇧🇹 🇧🇻 🇧🇼 🇧🇾 🇧🇿 🇨🇦 🇨🇨 🇨🇩 🇨🇫 🇨🇬 🇨🇭 🇨🇮 🇨🇰 🇨🇱 🇨🇲 🇨🇳 🇨🇴 🇨🇷 🇨🇺 🇨🇻 🇨🇼 🇨🇽 🇨🇾 🇨🇿 🇩🇪 🇩🇯 🇩🇰 🇩🇲 🇩🇴 🇩🇿 🇪🇨 🇪🇪 🇪🇬 🇪🇭 🇪🇷 🇪🇸 🇪🇹 🇫🇮 🇫🇯 🇫🇰 🇫🇲 🇫🇴 🇫🇷 🇬🇦 🇬🇧 🇬🇩 🇬🇪 🇬🇫 🇬🇬 🇬🇭 🇬🇮 🇬🇱 🇬🇲 🇬🇳 🇬🇵 🇬🇶 🇬🇷 🇬🇸 🇬🇹 🇬🇺 🇬🇼 🇬🇾 🇭🇰 🇭🇲 🇭🇳 🇭🇷 🇭🇹 🇭🇺 🇮🇩 🇮🇪 🇮🇱 🇮🇲 🇮🇳 🇮🇴 🇮🇶 🇮🇷 🇮🇸 🇮🇹 🇯🇪 🇯🇲 🇯🇴 🇯🇵 🇰🇪 🇰🇬 🇰🇭 🇰🇮 🇰🇲 🇰🇳 🇰🇵 🇰🇷 🇰🇼 🇰🇾 🇰🇿 🇱🇦 🇱🇧 🇱🇨 🇱🇮 🇱🇰 🇱🇷 🇱🇸 🇱🇹 🇱🇺 🇱🇻 🇱🇾 🇲🇦 🇲🇨 🇲🇩 🇲🇪 🇲🇫 🇲🇬 🇲🇭 🇲🇰 🇲🇱 🇲🇲 🇲🇳 🇲🇴 🇲🇵 🇲🇶 🇲🇷 🇲🇸 🇲🇹 🇲🇺 🇲🇻 🇲🇼 🇲🇽 🇲🇾 🇲🇿 🇳🇦 🇳🇨 🇳🇪 🇳🇫 🇳🇬 🇳🇮 🇳🇱 🇳🇴 🇳🇵 🇳🇷 🇳🇺 🇳🇿 🇴🇲 🇵🇦 🇵🇪 🇵🇫 🇵🇬 🇵🇭 🇵🇰 🇵🇱 🇵🇲 🇵🇳 🇵🇷 🇵🇸 🇵🇹 🇵🇼 🇵🇾 🇶🇦 🇷🇪 🇷🇴 🇷🇸 🇷🇺 🇷🇼 🇸🇦 🇸🇧 🇸🇨 🇸🇩 🇸🇪 🇸🇬 🇸🇭 🇸🇮 🇸🇯 🇸🇰 🇸🇱 🇸🇲 🇸🇳 🇸🇴 🇸🇷 🇸🇸 🇸🇹 🇸🇻 🇸🇽 🇸🇾 🇸🇿 🇹🇨 🇹🇩 🇹🇫 🇹🇬 🇹🇭 🇹🇯 🇹🇰 🇹🇱 🇹🇲 🇹🇳 🇹🇴 🇹🇷 🇹🇹 🇹🇻 🇹🇼 🇹🇿 🇺🇦 🇺🇬 🇺🇲 🇺🇸 🇺🇾 🇺🇿 🇻🇦 🇻🇨 🇻🇪 🇻🇬 🇻🇮 🇻🇳 🇻🇺 🇼🇫 🇼🇸 🇾🇪 🇾🇹 🇿🇦 🇿🇲 🇿🇼"
    };
    private static final String[] SYMBOL_TABS = {"★", "☯", "♟", "♪", "➤", "■", "⊕", "❝", "⌘", "🜁", "✂", "ツ"};
    private static final String[] SYMBOLS = {
        "✡ ✢ ✣ ✤ ✥ ✦ ✧ ✩ ✪ ✫ ✬ ✭ ✮ ✯ ✰ ✱ ✲ ✳ ✴ ✵ ✶ ✷ ✸ ✹ ✺ ✻ ✼ ✽ ✾ ✿ ❀ ❁ ❂ ❃ ❄ ❅ ❆ ❇ ❈ ❉ ❊ ❋",
        "☀ ☁ ☂ ☃ ☄ ★ ☆ ☇ ☘ ☙ ☠ ☡ ☢ ☣ ☤ ☥ ☦ ☧ ☨ ☩ ☪ ☫ ☬ ☮ ☯ ☳ ☸ ☼ ☽ ☾ ☿ ♀ ♁ ♂ ♄ ♅ ♇ ♈ ♉ ♊ ♋ ♌ ♍ ♎ ♏ ♐ ♑ ♒ ♓ ♰ ♱ ⚊ ⚋ ⚌ ⚍ ⚎ ⚏",
        "♔ ♕ ♖ ♗ ♘ ♙ ♚ ♛ ♜ ♝ ♞ ♟ ♠ ♡ ♢ ♣ ♤ ♥ ♦ ♧ ⚀ ⚁ ⚂ ⚄ ⚅ ⚆ ⚇ ⚈ ⚉ ⛀ ⛁ ⛂ ⛃",
        "♩ ♪ ♫ ♬ ♭ ♮ ♯ 𝄐 𝄑 𝄒 𝄞 𝄟 𝄠 𝅘𝅥𝅮 𝅘𝅥𝅯 𝅘𝅥𝅰 𝅘𝅥𝅱 𝅘𝅥𝅲 𝆔 𝆕 𝆗 𝆘 𝆜 𝆝 𝆲𝆭 𝆹𝅥𝅮 𝆹𝅥𝅯 𝆺𝅥𝅮 𝆺𝅥𝅯 𝇑",
        "← ↑ → ↓ ↔ ↕ ↖ ↗ ↘ ↙ ⇐ ⇑ ⇒ ⇓ ⇔ ➔ ➕ ➗ ➘ ➙ ➚ ➛ ➜ ➝ ➞ ➟ ➠ ➡ ➢ ➣ ➤ ➥ ➦ ➧ ➨ ➩ ➪ ➫ ➬ ➭ ➮ ➯ ➰ ➱ ➲ ➳ ➴ ➵ ➶ ➷ ➸ ➹ ➺ ➻ ➼ ➽ ➾ ⟰ ⟱ ⟲ ⟳ ⟴ ⟵ ⟶ ⟷ ⟸ ⟹ ⟺ ⟻ ⟼ ⟽ ⟾ ⟿ ⥀ ⥁ ⬀ ⬁ ⬂ ⬃ ⬄ ⬅ ⬆ ⬇ ⬈ ⬉ ⬊ ⬋ ⬌ ⬍ ⬎ ⬏ ⬐ ⬑",
        "■ □ ▢ ▣ ▤ ▥ ▦ ▧ ▨ ▩ ▪ ▫ ▲ △ ▶ ▷ ▼ ▽ ◀ ◁ ◆ ◇ ◈ ◉ ○ ◎ ● ◐ ◑ ◒ ◓ ☐ ☑ ☒ ❍ ❏ ❐ ❑ ❒ ❖ ❙ ⬒ ⬓ ⬔ ⬕ ⬖ ⬗ ⬘ ⬚ ⬛ ⬜ ⬝ ⬞ ⬟ ⬠ ⬡ ⬢ ⬣ ⬥ ⬦ ⬧ ⬨ ⬩ ⬪ ⬫ ⬭ ⬮ ⬯",
        "° ± × ÷ ‰ ∂ ∆ ∇ ∏ ∑ √ ∞ ∫ ≈ ≠ ≤ ≥ ⊕ ⊖ ⊗ ⊘ ⊙ ⊚ ⊛ ⊜ ⊝ ⊞ ⊟ ⊠ ⊡ ⟀ ⟁ ⟃ ⟄ ⟅ ⟆ ⟇ ⟈ ⟉ ⟊ ⟌ ⟎ ⟏ ⟐ ⟑ ⟒ ⟓ ⟔ ⟕ ⟖ ⟗ ⟘ ⟙ ⟚ ⟛ ⟜ ⟝ ⟞ ⟟ ⟠ ⟡ ⟢ ⟣ ⟤ ⟥ ⧀ ⧁ ⧂ ⧃ ⧅ ⧆ ⧇ ⧈ ⧉ ⧊ ⧋ ⧌ ⧍ ⧎ ⧏ ⧐ ⧑ ⧒ ⧓ ⧔ ⧕ ⧖ ⧗ ⧜ ⧝ ⧟ ⧠ ⧫ ⨀ ⨁ ⨂ ⩤ ⩥ ⩽ ⩾ ⪛ ⪜ ⫹ ⫺",
        "§ ¶ ๏ ༺ ༻ † ‡ • ‣ ※ ⁂ ❛ ❜ ❝ ❞ ❟ ❠ ❨ ❩ ❪ ❫ ❬ ❭ ❮ ❯ ❰ ❱ ❲ ❳ ❴ ❵ ❶ ❸ ❹ ❺ ❻ ❼ ❽ ❾ ❿ ➀ ➁ ➂ ➃ ➄ ➅ ➇ ➈ ➉ ➊ ➋ ➌ ➍ ➎ ➏ ➐ ➑ ➒ ➓ ⟦ ⟧ ⟨ ⟩ ⟪ ⟫ ⟬ ⟭ ⟮ ⟯ 、 。 〃 〄 々 〆 〇 〈 〉 《 》 「 」 『 』 【 】 〒 〖 〗 〠 〤 〰 〱 〲 〶 〸 〻 〼 〾 〿 ꧁ ꧂",
        "⌀ ⌂ ⌆ ⌇ ⌈ ⌊ ⌋ ⌍ ⌎ ⌏ ⌐ ⌒ ⌓ ⌔ ⌕ ⌖ ⌗ ⌘ ⌚ ⌛ ⌝ ⌞ ⌟ ⌠ ⌡ ⌣ ⌤ ⌥ ⌦ ⌧ ⌨ ⌫ ⌬ ⌮ ⌰ ⌱ ⌲ ⌳ ⌵ ⌶ ⌷ ⌸ ⌹ ⌺ ⌻ ⌼ ⌽ ⌾ ⌿ ⍀ ⍁ ⍃ ⍄ ⍅ ⍆ ⍇ ⍈ ⍉ ⍊ ⍋ ⍌ ⍍ ⍎ ⍏ ⍐ ⍑ ⍒ ⍓ ⍔ ⍕ ⍖ ⍗ ⍘ ⍙ ⍚ ⍜ ⍝ ⍞ ⍟ ⍠ ⍡ ⍢ ⍣ ⍤ ⍥ ⍦ ⍧ ⍬ ⍭ ⍰ ⍲ ⍴ ⍶ ⎅ ⎆ ⎇ ⎈ ⎉ ⎊ ⎋ ⎌ ⎍ ⎎ ⎏ ⎗ ⎘ ⎙ ⎚ ⏎ ⏭ ⏮ ⏯ ⏱ ⏲",
        "🜁 🜂 🜃 🜄 🜅 🜆 🜇 🜈 🜊 🜋 🜌 🜍 🜎 🜏 🜐 🜑 🜒 🜓 🜔 🜕 🜖 🜗 🜘 🜙 🜚 🜛 🜜 🜞 🜟 🜠 🜡 🜢 🜣 🜤 🜥 🜦 🜧 🜨 🜩 🜪 🜫 🜬 🜭 🜮 🜯 🜰 🜱 🜲 🜳 🜴 🜵 🜶 🜷 🜸 🜹 🜺 🜼 🜽 🜾 🜿 🝀 🝁 🝂 🝃 🝄 🝅 🝆 🝋 🝌 🝍 🝎 🝐 🝑 🝒 🝓 🝔 🝕 🝖 🝗 🝘 🝙 🝚 🝛 🝝 🝞 🝟 🝠 🝡 🝢 🝣 🝤 🝥 🝦 🝧 🝩 🝪 🝭 🝮 🝯 🝰 🝱",
        "☈ ☉ ☊ ☋ ☌ ☍ ☎ ☏ ☓ ☔ ☕ ☖ ☗ ☚ ☛ ☜ ☝ ☞ ☟ ☹ ☺ ♨ ♲ ♳ ♴ ♶ ♷ ♸ ♹ ♺ ♻ ♼ ♽ ♾ ♿ ⚐ ⚑ ⚒ ⚓ ⚔ ⚕ ⚖ ⚗ ⚘ ⚙ ⚚ ⚛ ⚜ ⚝ ⚞ ⚟ ⚠ ⚡ ⚢ ⚤ ⚥ ⚦ ⚧ ⚨ ⚩ ⚬ ⚭ ⚮ ⚯ ⚰ ⚱ ⚲ ⚳ ⚴ ⚵ ⚶ ⚷ ⚸ ⚹ ⚺ ⚻ ⚼ ⚿ ⛆ ⛇ ⛈ ⛉ ⛊ ⛋ ⛌ ⛍ ⛏ ⛐ ⛑ ⛒ ⛓ ⛕ ⛖ ⛗ ⛘ ⛙ ⛚ ⛛ ⛜ ⛞ ⛟ ⛠ ⛡ ⛢ ⛣ ⛤ ⛥ ⛦ ⛧ ⛨ ⛩ ⛫ ⛬ ⛭ ⛮ ⛯ ⛰ ⛱ ⛲ ⛴ ⛶ ⛷ ⛸ ⛹ ⛻ ⛼ ⛾ ⛿ ✁ ✂ ✃ ✄ ✆ ✇ ✈ ✉ ✋ ✌ ✍ ✎ ✏ ✐ ✑ ✒ ✓ ✔ ✕ ✖ ✗ ✘ ✙ ✚ ✛ ✜ ✝ ✞ ✟ ✠ ❚ ❡ ❢ ❣ ❤ ❥ ❦ ❧ 👌",
        "ॐ ➿ ⴰ ⸋ ⸙ ⸸ ツ 𖠁 𖠄 𖠅 𖠆 𖠎 𖤊"
    };
    private static final String[][] ALTERNATIVES = {
        {"q", "1"}, {"w", "2"}, {"e", "3"}, {"r", "4"}, {"t", "5"}, {"y", "6"}, {"u", "7"}, {"i", "8"}, {"o", "9"}, {"p", "0"},
        {"1", "¹ ½ ⅓ ¼ ⅛"}, {"2", "² ⅔"}, {"3", "³ ¾ ⅜"}, {"4", "⁴"}, {"5", "⅝ ⁵"}, {"6", "⁶"}, {"7", "⅞ ⁷"}, {"8", "⁸"}, {"9", "⁹"}, {"0", "ⁿ ∅"},
        {"₹", "₱ £ ¥ € $ ¢"}, {"$", "₱ £ ¥ € ₹ ¢"}, {"-", "— _ – ·"}, {"+", "±"}, {"(", "< { ["}, {")", "> } ]"},
        {"*", "† ★ ‡"}, {"\"", "“ ” „ « »"}, {"'", "‘ ’ ‚ ‹ ›"}, {"!", "¡"}, {"?", "¿ ‽"}, {"%", "‰ ℅"}, {"#", "№"}, {"&", "§"}, {"§", "¶"}, {"^", "↑ ↓ ← →"}, {"<", "≤ « ‹"}, {">", "≥ » ›"},
        {"=", "≠ ≈ ∞"}, {"•", "♪ ♥ ♠ ♦ ♣"}, {"π", "Π Ω μ"}, {"°", "′ ″"}, {".", ", ? ! : ; - @ # / &"}
    };
    private static final String[][] ICONS = {
        {"arrow", "l 20 12 4 12", "l 11 5 4 12 11 19"},
        {"close", "l 6 6 18 18", "l 18 6 6 18"},
        {"edit", "p 4 20 5 15.5 16 4.5 19.5 8 8.5 19"},
        {"trash", "l 4 7 20 7", "l 9 7 9 4 15 4 15 7", "l 6 7 7 20 17 20 18 7", "l 10 11 10 16", "l 14 11 14 16"},
        {"pin", "p 8 3 16 3 15 10 18 14 6 14 9 10", "l 12 14 12 21"},
        {"toggle", "b 8 7 11 7 13 7 16 7 19 7 21 9 21 12 21 15 19 17 16 17 13 17 11 17 8 17 5 17 3 15 3 12 3 9 5 7 8 7", "f", "c 16 12 2"},
        {"volume", "p 3 9 7 9 12 4 12 20 7 15 3 15", "b 15.5 8.5 17.5 10.5 17.5 13.5 15.5 15.5", "b 18 6 21.5 9.5 21.5 14.5 18 18"},
        {"vibrate", "p 8 4 16 4 16 20 8 20", "l 4.5 8 4.5 16", "l 2 10 2 14", "l 19.5 8 19.5 16", "l 22 10 22 14"},
        {"clock", "c 12 12 9", "l 12 7 12 12 16 14"},
        {"clipboard", "p 6 5 18 5 18 21 6 21", "p 9 3 15 3 15 7 9 7", "l 9 12 15 12", "l 9 16 15 16"},
        {"settings", "c 12 12 3", "p 10.5 3 13.5 3 14 5.6 16.2 6.6 18.5 5.2 20.6 7.6 19 9.7 19.6 11.4 21.5 12 21 14.8 18.6 15 17.4 17 18.4 19.4 15.8 21 14.2 19 12 19.3 10.8 21.4 8 20.5 8 18 6.200 16.8 3.8 17.6 2.6 14.8 4.6 13.4 4.5 11 2.6 9.800 3.8 7 6.2 7.2 7.6 5.800 7.4 3.6 10 3"},
        {"globe", "c 12 12 9", "o 7.5 3 16.5 21", "l 3 12 21 12"},
        {"undo", "l 9 5 4 10 9 15", "b 4 10 7 10 11 10 14 10 18 10 20 12.5 20 15.5 20 18.5 18 21 14 21"},
        {"palette", "b 12 3 7 3 3 7 3 12 3 17 7 21 12 21 14.5 21 14.5 19 13.5 18 12.5 16.5 13.5 15 15 15 16 15 17 15 18 15 20 15 21 13.5 21 12 21 7 17 3 12 3", "d 7.5 11.5", "d 10 7.5", "d 14.5 7.5"},
        {"resize", "l 12 3 12 21", "l 8 7 12 3 16 7", "l 8 17 12 21 16 17", "l 4 12 20 12"},
        {"symbols", "p 7 3 11 10 3 10", "p 14 4 21 4 21 11 14 11", "c 7 17.5 3.5", "l 14 14 21 21", "l 21 14 14 21"},
        {"share", "c 18 5 3", "c 6 12 3", "c 18 19 3", "l 8.6 10.5 15.4 6.5", "l 8.6 13.5 15.4 17.5"},
        {"person", "c 12 8 4", "b 4 20 4 16 7.5 14 12 14 16.5 14 20 16 20 20"},
        {"smile", "c 12 12 9", "b 8 14 10 17 14 17 16 14", "d 9 9.5", "d 15 9.5"},
        {"back", "p 8 5 21 5 21 19 8 19 2 12", "l 11 9 17 15", "l 17 9 11 15"},
        {"enter", "l 20 5 20 12 5 12", "l 9 8 5 12 9 16"},
        {"check", "l 4 12 9 17 20 6"},
        {"shift", "p 12 3 21 12 16 12 16 20 8 20 8 12 3 12"},
        {"shift_on", "f", "p 12 3 21 12 16 12 16 20 8 20 8 12 3 12"},
        {"caps", "f", "p 12 2 21 11 16 11 16 17 8 17 8 11 3 11", "p 8 19.5 16 19.5 16 21.5 8 21.5"}
    };
    private final java.util.HashMap<String, ArrayList<String>> ready = new java.util.HashMap<>();
    private LinearLayout root;
    private final ArrayList<TextView> letters = new ArrayList<>();
    private final ArrayList<View> sized = new ArrayList<>();
    private final ArrayList<Integer> heights = new ArrayList<>();
    private ImageView shiftKey;
    private PopupWindow popup;
    private boolean drawnPassword;
    private int stripScroll = 0;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override public void onCreate() {
        super.onCreate();
        try (InputStream in = getAssets().open("fonts.json");
             Scanner s = new Scanner(in, "UTF-8").useDelimiter("\\A")) {
            fonts = new JSONArray(s.next());
        } catch (Exception ignored) { }
        font = getSharedPreferences("k", MODE_PRIVATE).getInt("font3", -1);
        theme = getSharedPreferences("k", MODE_PRIVATE).getInt("theme", 1);
        if (theme < 0 || theme >= THEMES.length) theme = 1;
        sound = getSharedPreferences("k", MODE_PRIVATE).getBoolean("sound", false);
        vibrate = getSharedPreferences("k", MODE_PRIVATE).getBoolean("vibrate", true);
        clips = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        clips.addPrimaryClipChangedListener(clipListener);
        scale = clamp(getSharedPreferences("k", MODE_PRIVATE).getFloat("scale", 1f));
    }

    @Override public void onDestroy() {
        clips.removePrimaryClipChangedListener(clipListener);
        super.onDestroy();
    }

    @Override public View onCreateInputView() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(2), dp(4), dp(2), dp(8));
        draw();
        return root;
    }

    @Override public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        int var = info.inputType & InputType.TYPE_MASK_VARIATION;
        password = (cls == InputType.TYPE_CLASS_TEXT && (var == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || var == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                || var == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))
                || (cls == InputType.TYPE_CLASS_NUMBER && var == InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        if (restarting && root != null && password == drawnPassword) return;
        page = cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE ? 3 : 0;
        shift = 0;
        emoji = false;
        kaomoji = false;
        symbolPanel = false;
        themes = false;
        resizing = false;
        settings = false;
        clipboard = false;
        switcher = false;
        selecting = false;
        confirmClear = false;
        chosen.clear();
        draw();
    }

    @Override public void onFinishInputView(boolean finishing) {
        dismiss();
        handler.removeCallbacksAndMessages(null);
        super.onFinishInputView(finishing);
    }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    private static float clamp(float v) { return Math.max(0.8f, Math.min(1.35f, v)); }

    private void sized(View v, int height) {
        sized.add(v);
        heights.add(height);
    }

    private void applyScale() {
        for (int i = 0; i < sized.size(); i++) {
            ViewGroup.LayoutParams lp = sized.get(i).getLayoutParams();
            lp.height = Math.round(heights.get(i) * scale);
            sized.get(i).setLayoutParams(lp);
        }
    }

    private String style(String s) {
        if (password || font < 0 || font >= fonts.length()) return s;
        JSONObject m = fonts.optJSONObject(font).optJSONObject("m");
        return m.optString(s, s);
    }

    private void draw() {
        if (root == null) return;
        dismiss();
        root.removeAllViews();
        root.setBackgroundColor(THEMES[theme][0]);
        letters.clear();
        sized.clear();
        heights.clear();
        shiftKey = null;
        drawnPassword = password;
        if (emoji) { drawPanel(kaomoji ? 2 : 0); return; }
        if (symbolPanel) { drawPanel(1); return; }
        if (switcher) { drawSwitcher(); return; }
        if (settings) { drawSettings(); return; }
        if (clipboard) { drawClipboard(); return; }
        if (themes) { drawThemes(); return; }
        if (resizing) drawResizeBar();
        else {
            drawToolbar();
            drawFonts();
        }
        if (page == 3) drawNumbers();
        else drawKeys();
    }

    private void drawToolbar() {
        LinearLayout bar = row();
        tool(bar, "globe", "Change keyboard", () -> openSwitcher());
        tool(bar, "settings", "Settings", () -> { settings = true; draw(); });
        tool(bar, "clipboard", "Clipboard", () -> { saveClip(); clipboard = true; selecting = false; confirmClear = false; chosen.clear(); draw(); });
        tool(bar, "symbols", "Symbols", () -> { symbolPanel = true; draw(); });
        tool(bar, "share", "Share", this::share);
        tool(bar, "person", "Creator", this::openCreator);
        root.addView(bar);
    }

    private void tool(LinearLayout bar, String res, String label, Runnable action) {
        ImageView v = icon(res, label);
        v.setOnClickListener(x -> {
            feedback();
            action.run();
        });
        bar.addView(v, new LinearLayout.LayoutParams(0, dp(38), 1));
    }

    private ImageView icon(String res, String label) {
        ImageView v = new ImageView(this);
        v.setImageDrawable(picture(res));
        v.setScaleType(ImageView.ScaleType.CENTER);
        v.setContentDescription(label);
        return v;
    }

    private Drawable picture(String name) {
        String[] found = ICONS[0];
        for (String[] i : ICONS)
            if (i[0].equals(name)) found = i;
        final String[] ops = found;
        final int color = THEMES[theme][3];
        final int size = dp(24);
        return new Drawable() {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override public void draw(Canvas canvas) {
                canvas.save();
                canvas.translate(getBounds().left, getBounds().top);
                canvas.scale(getBounds().width() / 24f, getBounds().height() / 24f);
                paint.setColor(color);
                paint.setStrokeWidth(1.8f);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                paint.setStyle(Paint.Style.STROKE);
                for (int i = 1; i < ops.length; i++) {
                    if (ops[i].equals("f")) { paint.setStyle(Paint.Style.FILL_AND_STROKE); continue; }
                    String[] part = ops[i].split(" ");
                    float[] n = new float[part.length - 1];
                    for (int j = 0; j < n.length; j++) n[j] = Float.parseFloat(part[j + 1]);
                    Path path = new Path();
                    if (part[0].equals("c")) path.addCircle(n[0], n[1], n[2], Path.Direction.CW);
                    else if (part[0].equals("o")) path.addOval(new RectF(n[0], n[1], n[2], n[3]), Path.Direction.CW);
                    else if (part[0].equals("d")) path.addCircle(n[0], n[1], 0.4f, Path.Direction.CW);
                    else {
                        path.moveTo(n[0], n[1]);
                        if (part[0].equals("b"))
                            for (int j = 2; j + 5 < n.length; j += 6) path.cubicTo(n[j], n[j + 1], n[j + 2], n[j + 3], n[j + 4], n[j + 5]);
                        else
                            for (int j = 2; j + 1 < n.length; j += 2) path.lineTo(n[j], n[j + 1]);
                        if (part[0].equals("p")) path.close();
                    }
                    canvas.drawPath(path, paint);
                }
                canvas.restore();
            }
            @Override public void setAlpha(int a) { paint.setAlpha(a); }
            @Override public void setColorFilter(ColorFilter f) { paint.setColorFilter(f); }
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
            @Override public int getIntrinsicWidth() { return size; }
            @Override public int getIntrinsicHeight() { return size; }
        };
    }

    private void drawFonts() {
        final HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout strip = new LinearLayout(this);
        for (int i = -1; i < fonts.length(); i++) {
            final int id = i;
            String label = "Normal";
            if (i >= 0) {
                JSONObject m = fonts.optJSONObject(i).optJSONObject("m");
                label = m.optString("A", "A") + m.optString("b", "b") + m.optString("c", "c");
            }
            TextView k = key(label, id == font, () -> {
                stripScroll = scroll.getScrollX();
                font = id;
                getSharedPreferences("k", MODE_PRIVATE).edit().putInt("font3", id).apply();
                draw();
            });
            k.setTextSize(18);
            k.setPadding(dp(14), 0, dp(14), 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(34));
            lp.setMargins(dp(2), dp(2), dp(2), dp(4));
            strip.addView(k, lp);
        }
        scroll.addView(strip);
        root.addView(scroll);
        scroll.post(() -> scroll.scrollTo(stripScroll, 0));
    }

    private void drawResizeBar() {
        LinearLayout bar = row();
        TextView reset = key("Reset", false, () -> {
            scale = 1f;
            applyScale();
            saveScale();
        });
        reset.setTextSize(15);
        bar.addView(reset, new LinearLayout.LayoutParams(0, dp(48), 2));
        TextView handle = view("\u2501\u2501\u2501\nDrag Up Or Down To Resize", true);
        handle.setSingleLine(false);
        handle.setTextSize(14);
        final float[] start = new float[2];
        handle.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                start[0] = e.getRawY();
                start[1] = scale;
            } else if (a == MotionEvent.ACTION_MOVE) {
                scale = clamp(start[1] + (start[0] - e.getRawY()) / dp(188));
                applyScale();
            } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) saveScale();
            return true;
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), 6);
        lp.setMargins(dp(4), 0, dp(4), 0);
        bar.addView(handle, lp);
        ImageView done = icon("check", "Done");
        done.setBackground(shape(THEMES[theme][1], 24));
        done.setOnClickListener(v -> { resizing = false; saveScale(); draw(); });
        bar.addView(done, new LinearLayout.LayoutParams(0, dp(48), 2));
        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(-1, -2);
        barParams.setMargins(0, 0, 0, dp(8));
        root.addView(bar, barParams);
    }

    private void saveScale() {
        getSharedPreferences("k", MODE_PRIVATE).edit().putFloat("scale", scale).apply();
    }

    private void drawKeys() {
        String[] rows = page == 0 ? new String[]{"q w e r t y u i o p", "a s d f g h j k l", "z x c v b n m"}
                : page == 1 ? new String[]{"1 2 3 4 5 6 7 8 9 0", "@ # \u20b9 _ & - + ( ) /", "* \" ' : ; ! ?"}
                : new String[]{"~ ` | \u2022 \u221a \u03c0 \u00f7 \u00d7 \u00a7 \u0394", "\u20ac \u00a5 $ \u00a2 ^ \u00b0 = { } \\", "% \u00a9 \u00ae \u2122 \u2713 [ ]"};
        for (int r = 0; r < 3; r++) {
            LinearLayout row = row();
            if (r == 2 && page == 0) {
                shiftKey = icon(shiftIcon(), "Shift");
                shiftKey.setBackground(shape(shift > 0 ? THEMES[theme][2] : functionColor(), 7));
                shiftKey.setOnClickListener(v -> {
                    feedback();
                    shift = (shift + 1) % 3;
                    updateShift();
                });
                add(row, shiftKey, 1.5f);
            } else if (r == 2) {
                add(row, function(page == 1 ? "=\\<" : "?123", () -> { page = page == 1 ? 2 : 1; draw(); }, 7), 1.5f);
            }
            for (String base : rows[r].split(" ")) {
                TextView k = charKey(base, page == 0);
                if (page == 0) letters.add(k);
                add(row, k, 1);
            }
            if (r == 2) add(row, backspace(), 1.5f);
            root.addView(row);
        }
        LinearLayout last = row();
        add(last, function(page == 0 ? "?123" : "Abc", () -> { page = page == 0 ? 1 : 0; shift = 0; draw(); }, 24), 1.5f);
        if (page == 2) add(last, tinted(charKey("<", false)), 1);
        else add(last, plain(",", functionColor()), 1);
        if (page == 0) {
            ImageView smile = icon("smile", "Emoji");
            smile.setBackground(shape(THEMES[theme][1], 7));
            smile.setOnClickListener(v -> { feedback(); emoji = true; kaomoji = false; draw(); });
            add(last, smile, 1);
        } else {
            TextView numbers = key("1 2\n3 4", false, () -> { page = 3; draw(); });
            numbers.setSingleLine(false);
            numbers.setTextSize(13);
            numbers.setLineSpacing(0, 0.9f);
            add(last, numbers, 1);
        }
        TextView space = key("Space", false, () -> commit(" "));
        space.setTextSize(16);
        space.setOnLongClickListener(v -> {
            openSwitcher();
            return true;
        });
        add(last, space, page == 0 ? 5 : 4.5f);
        if (page == 2) add(last, tinted(charKey(">", false)), 1);
        else add(last, charKey(".", false), 1);
        add(last, enterKey(), 1.5f);
        root.addView(last);
    }

    private void drawNumbers() {
        String[][] rows = {{"+", "1", "2", "3", "%"}, {"-", "4", "5", "6", "Space"}, {"*", "7", "8", "9", "back"}};
        for (String[] keys : rows) {
            LinearLayout row = row();
            for (int i = 0; i < keys.length; i++) {
                String s = keys[i];
                float weight = i == 0 || i == 4 ? 1 : 1.6f;
                if (s.equals("back")) add(row, backspace(), weight);
                else if (s.equals("Space")) add(row, function("\u2423", () -> commit(" "), 7), weight);
                else add(row, i == 0 || i == 4 ? plain(s, functionColor()) : charKey(s, false), weight);
            }
            root.addView(row);
        }
        LinearLayout last = row();
        add(last, function("Abc", () -> { page = 0; draw(); }, 24), 1);
        add(last, plain(",", functionColor()), 0.8f);
        add(last, function("?123", () -> { page = 1; draw(); }, 7), 0.8f);
        add(last, charKey("0", false), 1.6f);
        add(last, plain("=", THEMES[theme][1]), 0.8f);
        add(last, plain(".", functionColor()), 0.8f);
        add(last, enterKey(), 1);
        root.addView(last);
    }

    private int functionColor() {
        int a = THEMES[theme][1], b = THEMES[theme][2];
        return Color.rgb((Color.red(a) + Color.red(b)) / 2, (Color.green(a) + Color.green(b)) / 2, (Color.blue(a) + Color.blue(b)) / 2);
    }

    private TextView function(String label, Runnable action, int radius) {
        TextView t = key(label, false, action);
        t.setBackground(shape(functionColor(), radius));
        t.setTextSize(17);
        return t;
    }

    private TextView tinted(TextView t) {
        t.setBackground(shape(functionColor(), 7));
        return t;
    }

    private TextView plain(String s, int color) {
        TextView t = key(s, false, () -> commit(s));
        t.setBackground(shape(color, 7));
        return t;
    }

    private ImageView backspace() {
        ImageView v = icon("back", "Delete");
        v.setBackground(shape(functionColor(), 7));
        repeat(v, this::delete);
        return v;
    }

    private ImageView enterKey() {
        ImageView v = icon("enter", "Enter");
        v.setBackground(shape(functionColor(), 24));
        v.setOnClickListener(x -> {
            feedback();
            enter();
        });
        return v;
    }

    private String shiftIcon() {
        return shift == 2 ? "caps" : shift == 1 ? "shift_on" : "shift";
    }

    private String alternatives(String base) {
        for (String[] a : ALTERNATIVES)
            if (a[0].equals(base)) return a[1];
        return null;
    }

    private TextView charKey(String base, boolean letter) {
        final String hint = letter && "qwertyuiop".contains(base) ? alternatives(base) : null;
        TextView k = hint == null ? view(style(letter ? shifted(base) : base), false) : hinted(style(shifted(base)), hint);
        k.setTag(base);
        final String alternatives = alternatives(base);
        final int[] typed = {0};
        final float[] down = new float[2];
        final boolean[] moved = {false};
        final ArrayList<TextView> choices = new ArrayList<>();
        final int[] selected = {0};
        final Runnable hold = () -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic == null || !k.isAttachedToWindow()) return;
            ic.deleteSurroundingText(typed[0], 0);
            moved[0] = false;
            selected[0] = 0;
            showPopup(k, alternatives.split(" "), choices);
            feedback();
        };
        k.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) {
                dismiss();
                choices.clear();
                v.setAlpha(0.55f);
                feedback();
                String out = style(letter ? shifted(base) : base);
                typed[0] = out.length();
                commit(out);
                if (letter && shift == 1) { shift = 0; updateShift(); }
                down[0] = e.getRawX();
                down[1] = e.getRawY();
                if (alternatives != null) handler.postDelayed(hold, 350);
            } else if (a == MotionEvent.ACTION_MOVE && !choices.isEmpty()) {
                if (!moved[0] && Math.hypot(e.getRawX() - down[0], e.getRawY() - down[1]) < dp(12)) return true;
                moved[0] = true;
                selected[0] = choose(choices, e.getRawX(), e.getRawY());
            } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                v.setAlpha(1f);
                handler.removeCallbacks(hold);
                if (!choices.isEmpty()) {
                    if (a == MotionEvent.ACTION_UP) commit(style((String) choices.get(selected[0]).getTag()));
                    choices.clear();
                    dismiss();
                }
            }
            return true;
        });
        return k;
    }

    private void showPopup(View anchor, String[] items, ArrayList<TextView> choices) {
        int columns = Math.min(items.length, 5);
        int rows = (items.length + columns - 1) / columns;
        int cell = dp(42), height = dp(44), pad = dp(6);
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(columns);
        grid.setPadding(pad, pad, pad, pad);
        grid.setBackground(shape(THEMES[theme][1], 16));
        grid.setElevation(dp(8));
        for (String item : items) {
            TextView t = new TextView(this);
            t.setText(style(item));
            t.setTag(item);
            t.setTextSize(22);
            t.setGravity(Gravity.CENTER);
            t.setTextColor(THEMES[theme][3]);
            choices.add(t);
            grid.addView(t, new ViewGroup.LayoutParams(cell, height));
        }
        mark(choices, 0);
        int width = columns * cell + pad * 2;
        int[] at = new int[2];
        anchor.getLocationInWindow(at);
        int x = Math.max(dp(2), Math.min(at[0], root.getWidth() - width - dp(2)));
        int y = at[1] - rows * height - pad * 2 - dp(4);
        popup = new PopupWindow(grid, width, rows * height + pad * 2);
        popup.setTouchable(false);
        popup.setClippingEnabled(false);
        popup.showAtLocation(root, Gravity.NO_GRAVITY, x, y);
    }

    private int choose(ArrayList<TextView> choices, float x, float y) {
        int[] first = new int[2];
        choices.get(0).getLocationOnScreen(first);
        int columns = Math.min(choices.size(), 5);
        int rows = (choices.size() + columns - 1) / columns;
        int column = Math.max(0, Math.min(columns - 1, (int) ((x - first[0]) / dp(42))));
        int line = Math.max(0, Math.min(rows - 1, (int) ((y - first[1]) / dp(44))));
        int index = Math.min(choices.size() - 1, line * columns + column);
        mark(choices, index);
        return index;
    }

    private void mark(ArrayList<TextView> choices, int index) {
        for (int i = 0; i < choices.size(); i++)
            choices.get(i).setBackground(i == index ? shape(THEMES[theme][2], 22) : null);
    }

    private void dismiss() {
        if (popup != null) popup.dismiss();
        popup = null;
    }

    private void drawThemes() {
        LinearLayout line = null;
        for (int i = 0; i < THEMES.length; i++) {
            if (i % 3 == 0) {
                line = row();
                root.addView(line);
            }
            final int id = i;
            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setPadding(dp(4), dp(4), dp(4), dp(4));
            GradientDrawable border = new GradientDrawable();
            border.setCornerRadius(dp(10));
            if (i == theme) border.setStroke(dp(3), Color.rgb(34, 197, 94));
            tile.setBackground(border);
            LinearLayout preview = new LinearLayout(this);
            preview.setOrientation(LinearLayout.VERTICAL);
            preview.setPadding(dp(3), dp(6), dp(3), dp(6));
            preview.setBackground(shape(THEMES[i][0], 8));
            for (int keys : new int[]{10, 9, 7}) {
                LinearLayout r = row();
                r.setPadding(dp((10 - keys) * 4), 0, dp((10 - keys) * 4), 0);
                for (int k = 0; k < keys; k++) mini(r, THEMES[i][1], 1);
                preview.addView(r);
            }
            LinearLayout bottom = row();
            mini(bottom, THEMES[i][1], 2);
            mini(bottom, THEMES[i][1], 5);
            mini(bottom, THEMES[i][2], 2);
            preview.addView(bottom);
            tile.addView(preview);
            TextView name = new TextView(this);
            name.setText(THEME_NAMES[i]);
            name.setTextSize(13);
            name.setGravity(Gravity.CENTER);
            name.setTextColor(THEMES[theme][3]);
            tile.addView(name, new LinearLayout.LayoutParams(-1, dp(24)));
            tile.setOnClickListener(v -> {
                theme = id;
                getSharedPreferences("k", MODE_PRIVATE).edit().putInt("theme", id).apply();
                draw();
            });
            line.addView(tile, new LinearLayout.LayoutParams(0, -2, 1));
        }
        LinearLayout last = row();
        add(last, key("Abc", false, () -> { themes = false; draw(); }), 1);
        root.addView(last);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));
        return g;
    }

    private void mini(LinearLayout row, int color, float weight) {
        View key = new View(this);
        key.setBackground(shape(color, 2));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(13), weight);
        lp.setMargins(dp(1), dp(2), dp(1), dp(2));
        row.addView(key, lp);
    }

    private void share() {
        android.content.Intent send = new android.content.Intent(android.content.Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(android.content.Intent.EXTRA_TEXT,
                "Try Purvi Fonts keyboard: https://im-notcoder.github.io/purvi-fonts/install/");
        android.content.Intent chooser = android.content.Intent.createChooser(send, "Share Purvi Fonts");
        chooser.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(chooser);
    }

    private void openCreator() {
        android.content.Intent i = new android.content.Intent(this, MainActivity.class);
        i.putExtra("page", "creator");
        i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);
    }

    private void feedback() {
        if (sound) ((AudioManager) getSystemService(AUDIO_SERVICE)).playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD, 0.6f);
        if (vibrate && root != null) root.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }

    private TextView hinted(String label, final String hint) {
        TextView t = new TextView(this) {
            private final Paint small = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                small.setColor(THEMES[theme][3]);
                small.setAlpha(170);
                small.setTextSize(dp(10));
                small.setTextAlign(Paint.Align.RIGHT);
                canvas.drawText(hint, getWidth() - dp(5), dp(14), small);
            }
        };
        t.setText(label);
        t.setTextColor(THEMES[theme][3]);
        t.setTextSize(22);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        t.setBackground(shape(THEMES[theme][1], 7));
        return t;
    }

    private void openSwitcher() {
        if (Build.VERSION.SDK_INT < 28) {
            ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker();
            return;
        }
        switcher = true;
        emoji = false;
        symbolPanel = false;
        settings = false;
        clipboard = false;
        themes = false;
        resizing = false;
        draw();
    }

    private void drawSwitcher() {
        header("Change Keyboard", "arrow", () -> { switcher = false; draw(); });
        InputMethodManager manager = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        for (InputMethodInfo method : manager.getEnabledInputMethodList()) {
            final String id = method.getId();
            String app = method.loadLabel(getPackageManager()).toString();
            if (method.getPackageName().equals(getPackageName())) {
                choice(list, app, "Current Keyboard", true, () -> { switcher = false; draw(); });
                continue;
            }
            java.util.List<InputMethodSubtype> subtypes = manager.getEnabledInputMethodSubtypeList(method, true);
            if (subtypes.isEmpty()) choice(list, app, null, false, () -> switchInputMethod(id));
            for (final InputMethodSubtype subtype : subtypes) {
                CharSequence language = subtype.getDisplayName(this, method.getPackageName(), method.getServiceInfo().applicationInfo);
                choice(list, language.length() == 0 ? app : language.toString(), app, false, () -> switchInputMethod(id, subtype));
            }
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, Math.round(dp(180) * scale)));
        LinearLayout last = row();
        add(last, function("Language Settings", () -> {
            android.content.Intent open = new android.content.Intent(Settings.ACTION_INPUT_METHOD_SETTINGS);
            open.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(open);
        }, 24), 1);
        root.addView(last);
    }

    private void choice(LinearLayout list, String name, String detail, boolean current, Runnable action) {
        TextView t = key((current ? "\u2713   " : "      ") + name + (detail == null ? "" : "\n      " + detail), current, action);
        t.setSingleLine(false);
        t.setMaxLines(2);
        t.setTextSize(15);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding(dp(18), dp(8), dp(12), dp(8));
        t.setBackground(shape(THEMES[theme][current ? 2 : 1], 22));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(dp(6), dp(3), dp(6), dp(3));
        list.addView(t, lp);
    }

    private void drawSettings() {
        header("Settings", "arrow", () -> { settings = false; draw(); });
        LinearLayout first = row();
        tile(first, "resize", "Resize", false, () -> { settings = false; resizing = true; draw(); });
        tile(first, "palette", "Theme : " + THEME_NAMES[theme], false, () -> { settings = false; themes = true; draw(); });
        root.addView(first);
        LinearLayout second = row();
        tile(second, "volume", "Sound : " + (sound ? "On" : "Off"), sound, () -> {
            sound = !sound;
            getSharedPreferences("k", MODE_PRIVATE).edit().putBoolean("sound", sound).apply();
            draw();
        });
        tile(second, "vibrate", "Vibrate : " + (vibrate ? "On" : "Off"), vibrate, () -> {
            vibrate = !vibrate;
            getSharedPreferences("k", MODE_PRIVATE).edit().putBoolean("vibrate", vibrate).apply();
            if (vibrate) feedback();
            draw();
        });
        root.addView(second);
    }

    private void tile(LinearLayout line, String picture, String label, boolean active, Runnable action) {
        LinearLayout box = new LinearLayout(this);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(dp(14), 0, dp(8), 0);
        box.setBackground(shape(THEMES[theme][active ? 2 : 1], 14));
        box.addView(icon(picture, label), new LinearLayout.LayoutParams(dp(26), dp(32)));
        TextView text = note(label);
        text.setTextSize(15);
        text.setSingleLine(true);
        text.setGravity(Gravity.CENTER_VERTICAL);
        text.setPadding(dp(10), 0, 0, 0);
        box.addView(text, new LinearLayout.LayoutParams(0, dp(32), 1));
        box.setOnClickListener(v -> { feedback(); action.run(); });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, Math.round(dp(56) * scale), 1);
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        line.addView(box, lp);
    }

    private LinearLayout header(String title, String picture, Runnable back) {
        LinearLayout bar = row();
        bar.setGravity(Gravity.CENTER_VERTICAL);
        round(bar, picture, "Back", back);
        TextView t = note(title);
        t.setTextSize(18);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding(dp(12), 0, 0, 0);
        bar.addView(t, new LinearLayout.LayoutParams(0, dp(40), 1));
        root.addView(bar);
        return bar;
    }

    private ImageView round(LinearLayout bar, String picture, String label, Runnable action) {
        ImageView v = icon(picture, label);
        v.setBackground(shape(THEMES[theme][1], 20));
        v.setOnClickListener(x -> { feedback(); action.run(); });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(40), dp(40));
        lp.setMargins(dp(4), dp(2), dp(4), dp(2));
        bar.addView(v, lp);
        return v;
    }

    private JSONArray savedClips() {
        try {
            return new JSONArray(getSharedPreferences("k", MODE_PRIVATE).getString("clips", "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    private void storeClips(ArrayList<String> items) {
        JSONArray out = new JSONArray();
        for (String item : items) out.put(item);
        getSharedPreferences("k", MODE_PRIVATE).edit().putString("clips", out.toString()).apply();
    }

    private ArrayList<String> clipList() {
        JSONArray saved = savedClips();
        ArrayList<String> items = new ArrayList<>();
        for (int i = 0; i < saved.length(); i++) items.add(saved.optString(i));
        return items;
    }

    private void saveClip() {
        if (password || !getSharedPreferences("k", MODE_PRIVATE).getBoolean("clipon", true)) return;
        ClipData data = clips.getPrimaryClip();
        if (data == null || data.getItemCount() == 0) return;
        ClipDescription about = data.getDescription();
        if (about != null && about.getExtras() != null && about.getExtras().getBoolean("android.content.extra.IS_SENSITIVE")) return;
        CharSequence text = data.getItemAt(0).getText();
        if (text == null || text.length() == 0 || text.length() > 5000) return;
        if (pinList().contains(text.toString())) return;
        ArrayList<String> items = clipList();
        items.remove(text.toString());
        items.add(0, text.toString());
        while (items.size() > 20) items.remove(items.size() - 1);
        storeClips(items);
    }

    private ArrayList<String> pinList() {
        ArrayList<String> items = new ArrayList<>();
        try {
            JSONArray saved = new JSONArray(getSharedPreferences("k", MODE_PRIVATE).getString("pins", "[]"));
            for (int i = 0; i < saved.length(); i++) items.add(saved.optString(i));
        } catch (JSONException ignored) { }
        return items;
    }

    private void storePins(ArrayList<String> items) {
        JSONArray out = new JSONArray();
        for (String item : items) out.put(item);
        getSharedPreferences("k", MODE_PRIVATE).edit().putString("pins", out.toString()).apply();
    }

    private void drawClipboard() {
        final ArrayList<String> items = clipList();
        final ArrayList<String> pins = pinList();
        final boolean on = getSharedPreferences("k", MODE_PRIVATE).getBoolean("clipon", true);
        if (selecting) {
            LinearLayout bar = header("Select Items", "close", () -> { selecting = false; chosen.clear(); draw(); });
            round(bar, "trash", "Delete", () -> {
                items.removeAll(chosen);
                pins.removeAll(chosen);
                storeClips(items);
                storePins(pins);
                selecting = false;
                chosen.clear();
                draw();
            });
            round(bar, "pin", "Pin or unpin", () -> {
                for (String item : chosen) {
                    if (pins.remove(item)) items.add(0, item);
                    else {
                        items.remove(item);
                        pins.add(0, item);
                    }
                }
                storeClips(items);
                storePins(pins);
                selecting = false;
                chosen.clear();
                draw();
            });
        } else {
            LinearLayout bar = header("Clipboard", "arrow", () -> { clipboard = false; draw(); });
            ImageView power = round(bar, "toggle", "Clipboard on or off", () -> {
                getSharedPreferences("k", MODE_PRIVATE).edit().putBoolean("clipon", !on).apply();
                draw();
            });
            if (on) power.setBackground(shape(THEMES[theme][2], 20));
            round(bar, "edit", "Select Items", () -> { selecting = true; draw(); });
            TextView clear = key("Clear All", false, () -> { confirmClear = !items.isEmpty(); draw(); });
            clear.setTextSize(13);
            clear.setBackground(shape(THEMES[theme][1], 20));
            clear.setPadding(dp(12), 0, dp(12), 0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(40));
            lp.setMargins(dp(4), dp(2), dp(4), dp(2));
            bar.addView(clear, lp);
        }
        if (confirmClear && !selecting) {
            LinearLayout ask = row();
            ask.setGravity(Gravity.CENTER_VERTICAL);
            TextView question = note("Clear All Recent Items?");
            question.setTextSize(14);
            ask.addView(question, new LinearLayout.LayoutParams(0, dp(40), 1));
            TextView no = key("Cancel", false, () -> { confirmClear = false; draw(); });
            TextView yes = key("Clear", true, () -> {
                storeClips(new ArrayList<String>());
                confirmClear = false;
                draw();
            });
            for (TextView button : new TextView[]{no, yes}) {
                button.setTextSize(14);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(80), dp(36));
                lp.setMargins(dp(4), dp(2), dp(4), dp(2));
                ask.addView(button, lp);
            }
            root.addView(ask);
        }
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        if (items.isEmpty() && pins.isEmpty())
            list.addView(note(on ? "Clipboard Is Empty" : "Clipboard Is Off"), new LinearLayout.LayoutParams(-1, Math.round(dp(180) * scale)));
        cards(list, "Pinned", pins);
        cards(list, "Recent", items);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, Math.round(dp(confirmClear && !selecting ? 170 : 214) * scale)));
    }

    private void cards(LinearLayout list, String title, ArrayList<String> items) {
        if (items.isEmpty()) return;
        TextView label = note(title);
        label.setGravity(Gravity.CENTER_VERTICAL);
        label.setPadding(dp(8), 0, 0, 0);
        list.addView(label, new LinearLayout.LayoutParams(-1, dp(28)));
        LinearLayout line = row();
        list.addView(line);
        LinearLayout[] columns = new LinearLayout[2];
        for (int c = 0; c < 2; c++) {
            columns[c] = new LinearLayout(this);
            columns[c].setOrientation(LinearLayout.VERTICAL);
            line.addView(columns[c], new LinearLayout.LayoutParams(0, -2, 1));
        }
        for (int i = 0; i < items.size(); i++) {
            final String item = items.get(i);
            String shown = item.length() > 300 ? item.substring(0, 300) : item;
            TextView t = view(selecting ? (chosen.contains(item) ? "\u25c9  " : "\u25cb  ") + shown : shown, selecting && chosen.contains(item));
            t.setSingleLine(false);
            t.setMaxLines(4);
            t.setEllipsize(TextUtils.TruncateAt.END);
            t.setTextSize(14);
            t.setGravity(Gravity.TOP);
            t.setPadding(dp(12), dp(10), dp(12), dp(10));
            t.setOnClickListener(v -> {
                feedback();
                if (!selecting) commit(item);
                else {
                    if (!chosen.remove(item)) chosen.add(item);
                    draw();
                }
            });
            t.setOnLongClickListener(v -> {
                feedback();
                selecting = true;
                if (!chosen.contains(item)) chosen.add(item);
                draw();
                return true;
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.setMargins(dp(4), dp(4), dp(4), dp(4));
            columns[i % 2].addView(t, lp);
        }
    }

    private TextView note(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(13);
        t.setTextColor(THEMES[theme][3]);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private ArrayList<String> recentFaces() {
        ArrayList<String> items = new ArrayList<>();
        for (String e : getSharedPreferences("k", MODE_PRIVATE).getString("recentFaces", "").split("\n"))
            if (!e.isEmpty()) items.add(e);
        return items;
    }

    private ArrayList<String> recent(boolean symbols) {
        ArrayList<String> items = new ArrayList<>();
        for (String e : getSharedPreferences("k", MODE_PRIVATE).getString(symbols ? "recentSymbols" : "recent", "").split(" "))
            if (!e.isEmpty() && (symbols || isEmoji(e))) items.add(e);
        return items;
    }

    private boolean isEmoji(String e) {
        for (String group : EMOJIS)
            if ((" " + group + " ").contains(" " + e + " ")) return true;
        return false;
    }

    private void rememberFace(String e) {
        ArrayList<String> items = recentFaces();
        items.remove(e);
        items.add(0, e);
        while (items.size() > 16) items.remove(items.size() - 1);
        getSharedPreferences("k", MODE_PRIVATE).edit().putString("recentFaces", TextUtils.join("\n", items)).apply();
    }

    private void remember(String e, boolean symbols) {
        ArrayList<String> items = recent(symbols);
        items.remove(e);
        items.add(0, e);
        while (items.size() > 32) items.remove(items.size() - 1);
        getSharedPreferences("k", MODE_PRIVATE).edit().putString(symbols ? "recentSymbols" : "recent", TextUtils.join(" ", items)).apply();
    }

    private void drawPanel(final int kind) {
        final boolean symbols = kind == 1, faces = kind == 2;
        final int columns = faces ? 4 : 8;
        final String[] names = faces ? KAOMOJI_NAMES : symbols ? SYMBOL_TABS : TABS;
        final ArrayList<String[]> lines = new ArrayList<>();
        final ArrayList<Integer> owners = new ArrayList<>();
        final int[] first = new int[names.length + 1];
        Paint paint = new Paint();
        for (int g = 0; g <= names.length; g++) {
            ArrayList<String> items = new ArrayList<>();
            if (g == 0) items = faces ? recentFaces() : recent(symbols);
            else if (faces) for (String s : KAOMOJI[g - 1]) items.add(s);
            else items = usable(paint, symbols, g - 1);
            first[g] = lines.size();
            if (g == 0 || !items.isEmpty()) {
                lines.add(new String[]{"\u0001", g == 0 ? "Recently Used" : (faces ? KAOMOJI_NAMES : symbols ? SYMBOL_NAMES : EMOJI_NAMES)[g - 1]});
                owners.add(g);
            }
            ArrayList<String> line = new ArrayList<>();
            int used = 0;
            for (String item : items) {
                int width = faces ? span(paint, item) : 1;
                if (used + width > columns) {
                    lines.add(line.toArray(new String[0]));
                    owners.add(g);
                    line.clear();
                    used = 0;
                }
                line.add(item);
                used += width;
            }
            if (!line.isEmpty()) {
                lines.add(line.toArray(new String[0]));
                owners.add(g);
            }
            if (g == 0 && items.isEmpty()) {
                lines.add(new String[0]);
                owners.add(0);
            }
        }

        final HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tabs = row();
        final View[] tabViews = new View[names.length + 1];
        final int[] current = {-1};
        final ListView list = new ListView(this);
        final java.util.function.IntConsumer select = g -> {
            if (g == current[0]) return;
            current[0] = g;
            for (int i = 0; i < tabViews.length; i++)
                tabViews[i].setBackground(new InsetDrawable(shape(THEMES[theme][i == g ? 2 : 1], 7), dp(2), dp(3), dp(2), dp(3)));
            scroll.smoothScrollTo(Math.max(0, tabViews[g].getLeft() - dp(120)), 0);
        };
        for (int g = 0; g <= names.length; g++) {
            final int id = g;
            View tab;
            if (g == 0) {
                ImageView clock = icon("clock", "Recently Used");
                tab = clock;
            } else {
                TextView t = view(names[g - 1], false);
                t.setTextSize(faces ? 15 : 19);
                if (faces) t.setPadding(dp(14), 0, dp(14), 0);
                tab = t;
            }
            tab.setOnClickListener(v -> {
                feedback();
                select.accept(id);
                list.setSelection(first[id]);
            });
            tabViews[g] = tab;
            if (g > 0 && first[g] == (g < names.length ? first[g + 1] : lines.size())) tab.setVisibility(View.GONE);
            tabs.addView(tab, new LinearLayout.LayoutParams(faces && g > 0 ? -2 : dp(42), dp(44)));
        }
        scroll.addView(tabs);
        root.addView(scroll);

        list.setDivider(null);
        list.setAdapter(new ArrayAdapter<String[]>(this, 0, lines) {
            @Override public int getViewTypeCount() { return 2; }
            @Override public int getItemViewType(int position) {
                String[] items = lines.get(position);
                return items.length > 0 && items[0].equals("\u0001") ? 1 : 0;
            }
            @Override public View getView(int position, View old, ViewGroup parent) {
                if (getItemViewType(position) == 1) return divider((LinearLayout) old, lines.get(position)[1]);
                LinearLayout line = (LinearLayout) old;
                if (line == null) {
                    line = row();
                    for (int i = 0; i < columns; i++) {
                        final TextView t = new TextView(FontKeyboard.this);
                        t.setTextSize(faces ? 14 : 24);
                        t.setTextColor(THEMES[theme][3]);
                        t.setGravity(Gravity.CENTER);
                        t.setSingleLine(true);
                        t.setEllipsize(TextUtils.TruncateAt.END);
                        t.setOnClickListener(v -> {
                            String s = t.getText().toString();
                            if (s.isEmpty()) return;
                            feedback();
                            commit(s);
                            if (faces) rememberFace(s);
                            else remember(s, symbols);
                        });
                        line.addView(t, new LinearLayout.LayoutParams(0, dp(42), 1));
                    }
                }
                String[] items = lines.get(position);
                int free = columns;
                Paint measure = new Paint();
                for (int i = 0; i < columns; i++) {
                    TextView t = (TextView) line.getChildAt(i);
                    String s = i < items.length ? items[i] : "";
                    t.setText(s);
                    if (!faces) continue;
                    int width = i < items.length ? span(measure, s) : i == items.length ? free : 0;
                    free -= width;
                    LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) t.getLayoutParams();
                    lp.weight = width;
                    t.setLayoutParams(lp);
                }
                return line;
            }
        });
        list.setOnScrollListener(new AbsListView.OnScrollListener() {
            private boolean touched = false;
            @Override public void onScrollStateChanged(AbsListView v, int state) {
                if (state != AbsListView.OnScrollListener.SCROLL_STATE_IDLE) touched = true;
            }
            @Override public void onScroll(AbsListView v, int top, int visible, int total) {
                if (touched && total > 0) select.accept(owners.get(top + visible >= total ? total - 1 : top));
            }
        });
        root.addView(list, new LinearLayout.LayoutParams(-1, Math.round(dp(168) * scale)));
        int start = (faces ? recentFaces() : recent(symbols)).isEmpty() ? 1 : 0;
        select.accept(start);
        list.setSelection(first[start]);

        LinearLayout last = row();
        add(last, function("Abc", () -> { emoji = false; symbolPanel = false; draw(); }, 24), 1.6f);
        if (!symbols) {
            ImageView smile = icon("smile", "Emoji");
            smile.setBackground(shape(faces ? THEMES[theme][1] : THEMES[theme][2], 20));
            smile.setOnClickListener(v -> { feedback(); kaomoji = false; draw(); });
            add(last, smile, 1.2f);
            TextView face = key(":-)", faces, () -> { kaomoji = true; draw(); });
            face.setTextSize(17);
            add(last, face, 1.2f);
        }
        add(last, key("Space", false, () -> commit(" ")), symbols ? 5 : 3);
        add(last, backspace(), 1.6f);
        root.addView(last);
    }

    private View divider(LinearLayout box, String title) {
        if (box == null) {
            box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            View rule = new View(this);
            rule.setBackgroundColor(THEMES[theme][2]);
            box.addView(rule, new LinearLayout.LayoutParams(-1, dp(1)));
            TextView t = note(title);
            t.setTextSize(12);
            t.setGravity(Gravity.CENTER_VERTICAL);
            t.setPadding(dp(8), 0, 0, 0);
            box.addView(t, new LinearLayout.LayoutParams(-1, dp(26)));
        }
        ((TextView) box.getChildAt(1)).setText(title);
        return box;
    }

    private int span(Paint paint, String s) {
        paint.setTextSize(14 * getResources().getDisplayMetrics().scaledDensity);
        float cell = (getResources().getDisplayMetrics().widthPixels - dp(4)) / 4f;
        return Math.max(1, Math.min(4, (int) Math.ceil((paint.measureText(s) + dp(10)) / cell)));
    }

    private ArrayList<String> usable(Paint paint, boolean symbols, int group) {
        String id = (symbols ? "s" : "e") + group;
        ArrayList<String> items = ready.get(id);
        if (items != null) return items;
        items = new ArrayList<>();
        for (String s : (symbols ? SYMBOLS : EMOJIS)[group].split(" "))
            if (!s.isEmpty() && supported(paint, s))
                items.add(symbols && s.length() == 1 && s.charAt(0) >= 0x2300 && s.charAt(0) < 0x2c00 ? s + "\ufe0e" : s);
        ready.put(id, items);
        return items;
    }

    private boolean supported(Paint paint, String s) {
        if (s.codePointAt(0) >= 0x1F000 && s.codePointAt(0) < 0x1F700 || s.indexOf('\u200d') >= 0 || s.indexOf('\ufe0f') >= 0)
            return paint.hasGlyph(s);
        for (int i = 0; i < s.length(); i += Character.charCount(s.codePointAt(i)))
            if (!paint.hasGlyph(new String(Character.toChars(s.codePointAt(i))))) return false;
        return true;
    }

    private LinearLayout row() { return new LinearLayout(this); }

    private void add(LinearLayout row, View v, float weight) {
        if (v.getBackground() != null)
            v.setBackground(new InsetDrawable(v.getBackground(), dp(2), dp(3), dp(2), dp(3)));
        row.addView(v, new LinearLayout.LayoutParams(0, Math.round(dp(47) * scale), weight));
        sized(v, dp(47));
    }

    private TextView view(String label, boolean active) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextColor(THEMES[theme][3]);
        t.setTextSize(22);
        t.setGravity(Gravity.CENTER);
        t.setSingleLine(true);
        t.setBackground(shape(THEMES[theme][active ? 2 : 1], 7));
        return t;
    }

    private TextView key(String label, boolean active, Runnable action) {
        TextView t = view(label, active);
        t.setOnClickListener(v -> {
            feedback();
            action.run();
        });
        return t;
    }

    private void repeat(View t, Runnable action) {
        final Runnable loop = new Runnable() {
            @Override public void run() { action.run(); handler.postDelayed(this, 60); }
        };
        t.setOnTouchListener((v, e) -> {
            int a = e.getActionMasked();
            if (a == MotionEvent.ACTION_DOWN) { v.setAlpha(0.55f); feedback(); action.run(); handler.postDelayed(loop, 400); }
            else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) { v.setAlpha(1f); handler.removeCallbacks(loop); }
            return true;
        });
    }

    private void commit(String s) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(s, 1);
    }

    private String shifted(String s) {
        return shift > 0 ? s.toUpperCase(java.util.Locale.ROOT) : s;
    }

    private void updateShift() {
        for (TextView k : letters) k.setText(style(shifted((String) k.getTag())));
        if (shiftKey == null) return;
        shiftKey.setImageDrawable(picture(shiftIcon()));
        ((GradientDrawable) ((InsetDrawable) shiftKey.getBackground()).getDrawable()).setColor(shift > 0 ? THEMES[theme][2] : functionColor());
    }

    private static boolean isMark(int cp) {
        int t = Character.getType(cp);
        return t == Character.NON_SPACING_MARK || t == Character.ENCLOSING_MARK || t == Character.COMBINING_SPACING_MARK;
    }

    private void delete() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        CharSequence selected = ic.getSelectedText(0);
        if (selected != null && selected.length() > 0) { ic.commitText("", 1); return; }
        CharSequence before = ic.getTextBeforeCursor(32, 0);
        if (before == null || before.length() == 0) { sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL); return; }
        int i = before.length();
        int flagLetters = 0;
        for (int j = i; j > 0; j -= 2) {
            int cp = Character.codePointBefore(before, j);
            if (cp < 0x1F1E6 || cp > 0x1F1FF) break;
            flagLetters++;
        }
        if (flagLetters > 0) { ic.deleteSurroundingText(flagLetters % 2 == 0 ? 4 : 2, 0); return; }
        while (i > 0) {
            int cp = Character.codePointBefore(before, i);
            i -= Character.charCount(cp);
            boolean skinTone = cp >= 0x1F3FB && cp <= 0x1F3FF;
            boolean joined = i > 0 && Character.codePointBefore(before, i) == 0x200D;
            if (!isMark(cp) && !skinTone && cp != 0x200D && !joined) break;
        }
        ic.deleteSurroundingText(before.length() - i, 0);
    }

    private void enter() {
        EditorInfo info = getCurrentInputEditorInfo();
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        int action = info.imeOptions & EditorInfo.IME_MASK_ACTION;
        if ((info.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0
                && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED)
            ic.performEditorAction(action);
        else sendKeyChar('\n');
    }
}
