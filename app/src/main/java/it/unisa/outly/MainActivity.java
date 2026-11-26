package it.unisa.outly;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayDeque;
import java.util.Deque;

public class MainActivity extends Activity {
    private static final int INK = Color.rgb(38, 58, 61);
    private static final int TEAL = Color.rgb(34, 144, 126);
    private static final int AQUA = Color.rgb(43, 166, 185);
    private static final int MUTED = Color.rgb(91, 116, 119);
    private static final int PALE = Color.rgb(237, 247, 244);
    private static final int FIELD = Color.rgb(246, 249, 248);
    private static final int BORDER = Color.rgb(216, 231, 227);
    private static final int RED = Color.rgb(170, 68, 68);
    private static final int WHITE = Color.WHITE;

    private FrameLayout root;
    private LinearLayout mainLayout;
    private FrameLayout contentFrame;
    private LinearLayout bottomNavigation;
    private String currentScreen = "login";
    private final Deque<String> history = new ArrayDeque<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setDecorFitsSystemWindows(true);
        getWindow().setStatusBarColor(WHITE);
        getWindow().setNavigationBarColor(WHITE);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        root = new FrameLayout(this);
        root.setBackgroundColor(WHITE);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(0, insets.getSystemWindowInsetTop(), 0, insets.getSystemWindowInsetBottom());
            return insets;
        });
        setContentView(root);
        root.requestApplyInsets();
        showLogin();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int fill, int stroke, float radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(radius));
        if (stroke != Color.TRANSPARENT) drawable.setStroke(dp(1), stroke);
        return drawable;
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout row() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }

    private LinearLayout.LayoutParams lp(int width, int height) {
        return new LinearLayout.LayoutParams(
            width < 0 ? width : dp(width), height < 0 ? height : dp(height));
    }

    private void margins(View view, int left, int top, int right, int bottom) {
        ViewGroup.LayoutParams raw = view.getLayoutParams();
        if (raw instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) raw;
            params.setMargins(dp(left), dp(top), dp(right), dp(bottom));
            view.setLayoutParams(params);
        }
    }

    private ScrollView scroll(LinearLayout content, int horizontalPadding) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        content.setPadding(dp(horizontalPadding), dp(12), dp(horizontalPadding), dp(24));
        scroll.addView(content, new ScrollView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private TextView title(String value) {
        TextView view = text(value, 22, INK, true);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setPadding(0, 0, 0, dp(18));
        return view;
    }

    private TextView action(String value, int fill, int foreground, int stroke, Runnable click) {
        TextView button = text(value, 15, foreground, true);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(12), 0, dp(12), 0);
        button.setMinHeight(dp(48));
        button.setBackground(shape(fill, stroke, 9));
        button.setElevation(dp(2));
        button.setClickable(true);
        button.setFocusable(true);
        button.setOnClickListener(view -> click.run());
        return button;
    }

    private TextView primaryAction(String value, Runnable click) {
        TextView button = action(value, TEAL, WHITE, TEAL, click);
        button.setMinHeight(dp(54));
        return button;
    }

    private TextView softAction(String value, Runnable click) {
        return action(value, PALE, TEAL, BORDER, click);
    }

    private TextView dangerAction(String value, Runnable click) {
        return action(value, WHITE, RED, BORDER, click);
    }

    private EditText input(String hint, int inputType, int height) {
        EditText editText = new EditText(this);
        editText.setSingleLine(height < 85 && (inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) == 0);
        editText.setTextSize(15);
        editText.setTextColor(INK);
        editText.setHintTextColor(Color.rgb(151, 174, 174));
        editText.setHint(hint);
        editText.setInputType(inputType);
        editText.setPadding(dp(14), dp(10), dp(14), dp(10));
        editText.setBackground(shape(FIELD, BORDER, 8));
        editText.setMinHeight(dp(height));
        return editText;
    }

    private TextView valueBox(String value, int height) {
        TextView view = text(value, 15, MUTED, false);
        view.setPadding(dp(14), dp(8), dp(14), dp(8));
        view.setBackground(shape(FIELD, BORDER, 8));
        view.setMinHeight(dp(height));
        return view;
    }

    private LinearLayout labeledField(String label, String hint, int inputType, int height) {
        LinearLayout group = column();
        TextView heading = text(label, 14, INK, true);
        group.addView(heading, lp(-1, -2));
        EditText editText = input(hint, inputType, height);
        LinearLayout.LayoutParams fieldParams = lp(-1, height);
        fieldParams.topMargin = dp(8);
        group.addView(editText, fieldParams);
        return group;
    }

    private LinearLayout labeledValue(String label, String value, int height) {
        LinearLayout group = column();
        group.addView(text(label, 14, INK, true), lp(-1, -2));
        TextView box = valueBox(value, height);
        LinearLayout.LayoutParams fieldParams = lp(-1, height);
        fieldParams.topMargin = dp(8);
        group.addView(box, fieldParams);
        return group;
    }

    private void showLogin() {
        currentScreen = "login";
        root.removeAllViews();
        ScrollView page = new ScrollView(this);
        page.setFillViewport(true);
        LinearLayout form = column();
        form.setPadding(dp(32), dp(14), dp(32), dp(30));

        TextView heading = text("Login", 30, INK, true);
        heading.setGravity(Gravity.CENTER);
        form.addView(heading, lp(-1, 54));

        TextView avatar = text("♙", 48, Color.BLACK, false);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(shape(PALE, BORDER, 50));
        avatar.setElevation(dp(3));
        LinearLayout.LayoutParams avatarParams = lp(68, 68);
        avatarParams.gravity = Gravity.CENTER_HORIZONTAL;
        avatarParams.topMargin = dp(12);
        avatarParams.bottomMargin = dp(28);
        form.addView(avatar, avatarParams);

        form.addView(labeledField("E-MAIL", "Inserisci e-mail",
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, 44), lp(-1, -2));
        LinearLayout.LayoutParams passParams = lp(-1, -2);
        passParams.topMargin = dp(12);
        form.addView(labeledField("PASSWORD", "Inserisci password",
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 44), passParams);

        TextView login = primaryAction("ACCEDI", () -> openApp("home", false));
        LinearLayout.LayoutParams loginParams = lp(-1, 54);
        loginParams.topMargin = dp(44);
        form.addView(login, loginParams);

        TextView register = text("sei nuovo? Registrati", 18, AQUA, false);
        register.setOnClickListener(view -> showRegistration());
        LinearLayout.LayoutParams registerParams = lp(-1, 42);
        registerParams.topMargin = dp(2);
        form.addView(register, registerParams);

        page.addView(form);
        root.addView(page, new FrameLayout.LayoutParams(-1, -1));
    }

    private void showRegistration() {
        currentScreen = "registration";
        root.removeAllViews();
        ScrollView page = new ScrollView(this);
        page.setFillViewport(true);
        LinearLayout form = column();
        form.setPadding(dp(32), dp(18), dp(32), dp(28));

        ImageView logo = logo(68);
        LinearLayout.LayoutParams logoParams = lp(68, 68);
        logoParams.gravity = Gravity.CENTER_HORIZONTAL;
        form.addView(logo, logoParams);
        TextView heading = text("Registrazione", 28, INK, true);
        heading.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams headingParams = lp(-1, 62);
        headingParams.bottomMargin = dp(10);
        form.addView(heading, headingParams);

        addField(form, "NOME", "Inserisci nome", InputType.TYPE_CLASS_TEXT, 42, 16);
        addField(form, "COGNOME", "Inserisci cognome", InputType.TYPE_CLASS_TEXT, 42, 16);
        addField(form, "E-MAIL", "Inserisci e-mail", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, 42, 16);
        addField(form, "PASSWORD", "Inserisci password", InputType.TYPE_TEXT_VARIATION_PASSWORD, 42, 16);
        addField(form, "TELEFONO", "Inserisci telefono", InputType.TYPE_CLASS_PHONE, 42, 16);
        TextView confirm = primaryAction("CONFERMA", () -> {
            Toast.makeText(this, "Registrazione completata", Toast.LENGTH_SHORT).show();
            showLogin();
        });
        LinearLayout.LayoutParams buttonParams = lp(-1, 54);
        buttonParams.topMargin = dp(42);
        form.addView(confirm, buttonParams);
        page.addView(form);
        root.addView(page, new FrameLayout.LayoutParams(-1, -1));
    }

    private void addField(LinearLayout parent, String label, String hint, int type, int height, int top) {
        int classBits = type & InputType.TYPE_MASK_CLASS;
        int inputType = classBits == 0 ? InputType.TYPE_CLASS_TEXT | type : type;
        LinearLayout group = labeledField(label, hint, inputType, height);
        LinearLayout.LayoutParams params = lp(-1, -2);
        params.topMargin = dp(top);
        parent.addView(group, params);
    }

    private LinearLayout selectField(String label, String[] choices) {
        return selectField(label, choices, 44);
    }

    private LinearLayout selectField(String label, String[] choices, int height) {
        LinearLayout group = column();
        group.addView(text(label, 14, INK, true), lp(-1, -2));
        LinearLayout select = row();
        select.setPadding(dp(14), 0, dp(14), 0);
        select.setBackground(shape(FIELD, BORDER, 8));
        TextView selectedValue = text("Scegli", 15, MUTED, false);
        select.addView(selectedValue, new LinearLayout.LayoutParams(0, -1, 1));
        TextView arrow = text("▾", 18, MUTED, false);
        arrow.setGravity(Gravity.CENTER);
        select.addView(arrow, lp(24, -1));
        LinearLayout.LayoutParams selectParams = lp(-1, height);
        selectParams.topMargin = dp(8);
        group.addView(select, selectParams);
        select.setOnClickListener(view -> new AlertDialog.Builder(this)
            .setItems(choices, (dialog, which) -> selectedValue.setText(choices[which])).show());
        return group;
    }

    private int typeFor(int type) {
        return (type & InputType.TYPE_MASK_CLASS) == 0 ? InputType.TYPE_CLASS_TEXT | type : type;
    }

    private ImageView logo(int size) {
        ImageView image = new ImageView(this);
        image.setImageResource(R.drawable.outly_logo);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setContentDescription("Logo Outly");
        return image;
    }

    private void openApp(String screen, boolean push) {
        if (push && currentScreen != screen) history.push(currentScreen);
        if (mainLayout == null) createMainLayout();
        root.removeAllViews();
        root.addView(mainLayout, new FrameLayout.LayoutParams(-1, -1));
        showContent(screen);
    }

    private void createMainLayout() {
        mainLayout = column();
        mainLayout.setBackgroundColor(WHITE);

        LinearLayout header = row();
        header.setPadding(dp(28), dp(10), dp(28), dp(6));
        TextView menu = text("☰", 23, INK, false);
        menu.setGravity(Gravity.CENTER);
        menu.setBackground(shape(WHITE, BORDER, 40));
        menu.setOnClickListener(view -> showMenu(view));
        header.addView(menu, lp(42, 42));
        View spacer = new View(this);
        header.addView(spacer, new LinearLayout.LayoutParams(0, dp(1), 1));
        header.addView(logo(52), lp(52, 52));
        mainLayout.addView(header, lp(-1, 64));

        contentFrame = new FrameLayout(this);
        mainLayout.addView(contentFrame, new LinearLayout.LayoutParams(-1, 0, 1));
        bottomNavigation = buildBottomNavigation();
        LinearLayout.LayoutParams navParams = lp(232, 64);
        navParams.gravity = Gravity.CENTER_HORIZONTAL;
        navParams.bottomMargin = dp(8);
        mainLayout.addView(bottomNavigation, navParams);
    }

    private LinearLayout buildBottomNavigation() {
        LinearLayout nav = row();
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(dp(6), dp(4), dp(6), dp(4));
        nav.setBackground(shape(WHITE, Color.BLACK, 22));
        String[] icons = {"⌂", "▤", "♙"};
        String[] labels = {"Home", "Prenotazioni", "Profilo"};
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            LinearLayout tab = column();
            tab.setGravity(Gravity.CENTER);
            TextView icon = text(icons[i], 24, MUTED, false);
            icon.setGravity(Gravity.CENTER);
            TextView label = text(labels[i], 11, MUTED, false);
            label.setGravity(Gravity.CENTER);
            tab.addView(icon, lp(-1, 27));
            tab.addView(label, lp(-1, 19));
            tab.setPadding(dp(4), dp(2), dp(4), dp(2));
            tab.setBackground(shape(WHITE, Color.TRANSPARENT, 12));
            tab.setOnClickListener(view -> {
                history.clear();
                showContent(index == 0 ? "home" : index == 1 ? "bookings" : "profile");
            });
            LinearLayout.LayoutParams tabParams = new LinearLayout.LayoutParams(0, -1, 1);
            nav.addView(tab, tabParams);
        }
        return nav;
    }

    private void updateBottomNavigation() {
        if (bottomNavigation == null) return;
        int selected = currentScreen.equals("bookings") || currentScreen.equals("participants") ? 1
            : currentScreen.equals("profile") || currentScreen.startsWith("organizer") || currentScreen.equals("report") ? 2 : 0;
        for (int i = 0; i < bottomNavigation.getChildCount(); i++) {
            LinearLayout tab = (LinearLayout) bottomNavigation.getChildAt(i);
            int color = i == selected ? TEAL : MUTED;
            tab.setBackground(shape(i == selected ? PALE : WHITE, Color.TRANSPARENT, 12));
            ((TextView) tab.getChildAt(0)).setTextColor(color);
            ((TextView) tab.getChildAt(1)).setTextColor(color);
            ((TextView) tab.getChildAt(1)).setTypeface(Typeface.DEFAULT, i == selected ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    private void showMenu(View anchor) {
        String[] options = {"Home", "Risultati ricerca", "Prenotazioni", "Profilo", "Gestione attivita", "Segnalazione cliente"};
        new AlertDialog.Builder(this).setItems(options, (dialog, which) -> {
            String[] screens = {"home", "results", "bookings", "profile", "organizer", "report"};
            navigate(screens[which]);
        }).show();
    }

    private void navigate(String screen) {
        openApp(screen, true);
    }

    private void showContent(String screen) {
        currentScreen = screen;
        if (contentFrame == null) return;
        contentFrame.removeAllViews();
        View page;
        switch (screen) {
            case "home": page = homePage(); break;
            case "filters": page = filtersPage(); break;
            case "results": page = resultsPage(); break;
            case "detail": page = detailPage(); break;
            case "bookings": page = bookingsPage(); break;
            case "participants": page = participantsPage(); break;
            case "profile": page = profilePage(); break;
            case "profile-edit": page = profileEditPage(); break;
            case "organizer-request": page = organizerRequestPage(); break;
            case "organizer": page = organizerPage(); break;
            case "activity-create": page = activityCreatePage(); break;
            case "report": page = reportPage(); break;
            default: page = homePage();
        }
        contentFrame.addView(page, new FrameLayout.LayoutParams(-1, -1));
        bottomNavigation.setVisibility(View.VISIBLE);
        updateBottomNavigation();
    }

    private View homePage() {
        FrameLayout frame = new FrameLayout(this);
        TextView prompt = text("Cosa vuoi fare oggi?", 20, INK, false);
        prompt.setGravity(Gravity.CENTER);
        prompt.setBackground(shape(WHITE, AQUA, 34));
        prompt.setElevation(dp(3));
        FrameLayout.LayoutParams promptParams = new FrameLayout.LayoutParams(-1, dp(58), Gravity.CENTER);
        promptParams.setMargins(dp(52), 0, dp(52), dp(8));
        frame.addView(prompt, promptParams);
        prompt.setOnClickListener(view -> navigate("filters"));
        return frame;
    }

    private View filtersPage() {
        LinearLayout body = column();
        body.addView(title("Cosa vuoi fare oggi?"), lp(-1, -2));
        addField(body, "costo", "€ 0,00", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL, 44, 8);
        addField(body, "tempo", "0 min", InputType.TYPE_CLASS_NUMBER, 44, 12);
        addFilterSelect(body, "socialità", new String[]{"Nessuna", "Bassa", "Media", "Alta"}, 12);
        addFilterSelect(body, "difficoltà tecnica", new String[]{"Nessuna", "Bassa", "Media", "Alta"}, 12);
        addFilterSelect(body, "difficoltà fisica", new String[]{"Nessuna", "Bassa", "Media", "Alta"}, 12);
        addFilterSelect(body, "caratteristiche di accessibilità",
            new String[]{"Sedia a rotelle", "Ascensore", "Difficoltà motorie", "Sensibilità sensoriali", "Interprete LIS"}, 12);
        addFilterSelect(body, "tipo attività", new String[]{"Arte", "Giochi", "Sport", "Natura", "Cultura"}, 12);
        TextView search = primaryAction("CERCA ATTIVITÀ", () -> navigate("results"));
        LinearLayout.LayoutParams actionParams = lp(-1, 54);
        actionParams.topMargin = dp(20);
        body.addView(search, actionParams);
        return scroll(body, 24);
    }

    private void addFilterSelect(LinearLayout parent, String label, String[] choices, int top) {
        LinearLayout group = selectField(label, choices);
        LinearLayout.LayoutParams params = lp(-1, -2);
        params.topMargin = dp(top);
        parent.addView(group, params);
    }

    private View resultsPage() {
        LinearLayout body = column();
        body.addView(title("Risultati ricerca"), lp(-1, -2));
        addActivityCard(body, 0, false);
        addActivityCard(body, 1, false);
        addActivityCard(body, 2, false);
        return scroll(body, 24);
    }

    private void addActivityCard(LinearLayout parent, int index, boolean organizer) {
        String[] names = {"CERAMICA PER TUTTI", "RECITAZIONE", "TREKKING"};
        String[] places = {"Vietri sul Mare", "Nocera Inferiore", "Cava de' Tirreni"};
        String[] prices = {"25 euro", "20 euro", "10 euro"};
        String[] compatibility = {"Compatibilità 90%", "Compatibilità 85%", "Compatibilità 78%"};
        String[] dates = {"il 10/11/2026 ore 10:30", "il 10/04/2026 ore 19:00", "il 15/05/2026 ore 08:00"};
        String[] addresses = {"Vietri sul Mare, via Vittorio II, 84019", "Nocera Inferiore, via Canale, 84014", "Cava de' Tirreni, Monte Castello, 84013"};
        String[] durations = {"durata: 2 ore", "durata: 5 ore", "durata: 3 ore"};
        String[] max = {"numero max di partecipanti: 10", "numero max di partecipanti: 20", "numero max di partecipanti: 15"};

        LinearLayout card = column();
        card.setPadding(dp(10), dp(12), dp(12), dp(12));
        card.setBackground(shape(WHITE, BORDER, 13));
        card.setElevation(dp(3));
        LinearLayout info = row();
        info.setGravity(Gravity.CENTER_VERTICAL);
        ImageView image = activityPhoto(index);
        info.addView(image, lp(92, organizer ? 78 : 74));

        LinearLayout details = column();
        details.setPadding(dp(10), 0, 0, 0);
        TextView name = text(names[index], 15, INK, true);
        details.addView(name, lp(-1, -2));
        if (organizer) {
            details.addView(text(dates[index], 12, INK, false), lp(-1, -2));
            details.addView(text(addresses[index], 12, INK, false), lp(-1, -2));
            details.addView(text(durations[index] + "    " + max[index], 11, MUTED, false), lp(-1, -2));
        } else {
            TextView place = text(places[index], 13, MUTED, false);
            LinearLayout.LayoutParams placeParams = lp(-1, -2);
            placeParams.topMargin = dp(4);
            details.addView(place, placeParams);
            TextView price = text(prices[index], 16, INK, true);
            LinearLayout.LayoutParams priceParams = lp(-1, -2);
            priceParams.topMargin = dp(3);
            details.addView(price, priceParams);
            TextView match = text(compatibility[index], 12, TEAL, true);
            match.setGravity(Gravity.CENTER);
            match.setBackground(shape(PALE, Color.TRANSPARENT, 8));
            LinearLayout.LayoutParams matchParams = lp(-1, 30);
            matchParams.topMargin = dp(5);
            details.addView(match, matchParams);
        }
        info.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
        card.addView(info, lp(-1, -2));

        LinearLayout.LayoutParams cardParams = lp(-1, -2);
        cardParams.bottomMargin = dp(16);
        parent.addView(card, cardParams);
        if (!organizer) card.setOnClickListener(view -> navigate("detail"));

        if (organizer) {
            LinearLayout buttons = row();
            TextView edit = softAction("MODIFICA", () -> navigate("activity-create"));
            TextView delete = dangerAction("ELIMINA", () -> confirm("Eliminare questa attività?", () -> {
                parent.removeView(card);
            }));
            buttons.addView(edit, new LinearLayout.LayoutParams(0, dp(42), 1));
            LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(0, dp(42), 1);
            deleteParams.leftMargin = dp(10);
            buttons.addView(delete, deleteParams);
            LinearLayout.LayoutParams buttonsParams = lp(-1, 42);
            buttonsParams.topMargin = dp(12);
            card.addView(buttons, buttonsParams);
        }
    }

    private ImageView activityPhoto(int index) {
        ImageView image = new ImageView(this);
        int[] resources = {R.drawable.ceramica, R.drawable.teatro, R.drawable.trekking};
        image.setImageResource(resources[index]);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(shape(FIELD, BORDER, 4));
        image.setClipToOutline(true);
        return image;
    }

    private View detailPage() {
        LinearLayout body = column();
        body.addView(title("Dettagli Attività"), lp(-1, -2));

        LinearLayout hero = row();
        ImageView photo = activityPhoto(0);
        hero.addView(photo, lp(142, 112));
        LinearLayout summary = column();
        summary.setPadding(dp(12), dp(10), dp(10), dp(10));
        summary.setBackground(shape(PALE, BORDER, 12));
        summary.addView(text("CERAMICA PER TUTTI", 14, INK, true), lp(-1, -2));
        summary.addView(text("il 10/11/2026 ore 10:30", 12, MUTED, false), lp(-1, -2));
        summary.addView(text("Vietri sul Mare, via Vittorio II, 84019", 12, MUTED, false), lp(-1, -2));
        summary.addView(text("durata: 2 ore", 12, MUTED, false), lp(-1, -2));
        summary.addView(text("numero max partecipanti: 10", 12, MUTED, false), lp(-1, -2));
        LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(0, dp(142), 1);
        summaryParams.leftMargin = dp(10);
        hero.addView(summary, summaryParams);
        body.addView(hero, lp(-1, 142));

        TextView descTitle = text("Descrizione attività", 16, INK, true);
        LinearLayout.LayoutParams descTitleParams = lp(-1, 34);
        descTitleParams.topMargin = dp(12);
        body.addView(descTitle, descTitleParams);
        TextView description = valueBox("Lezione dedicata alla creazione di vasi in stile vietrese", 62);
        body.addView(description, lp(-1, 68));

        LinearLayout firstRow = row();
        addPair(firstRow, "Costo", "€ 25,00");
        addPair(firstRow, "Tipologia attività", "Arte");
        LinearLayout.LayoutParams pairParams = lp(-1, 68);
        pairParams.topMargin = dp(12);
        body.addView(firstRow, pairParams);
        LinearLayout secondRow = row();
        addPair(secondRow, "Preferenze di socialità", "Basso");
        addPair(secondRow, "Numero di prenotazioni", "22");
        LinearLayout.LayoutParams secondParams = lp(-1, 68);
        secondParams.topMargin = dp(12);
        body.addView(secondRow, secondParams);
        LinearLayout thirdRow = row();
        addPair(thirdRow, "Difficoltà tecnica", "Nessuna");
        addPair(thirdRow, "Difficoltà fisica", "Nessuna");
        LinearLayout.LayoutParams thirdParams = lp(-1, 68);
        thirdParams.topMargin = dp(12);
        body.addView(thirdRow, thirdParams);
        body.addView(labeledValue("Caratteristiche di accessibilità", "Alta", 40), lp(-1, 66));

        TextView book = primaryAction("PRENOTA", () ->
            new AlertDialog.Builder(this).setMessage("Vuoi prenotare questa attività?")
                .setNegativeButton("ANNULLA", null)
                .setPositiveButton("PRENOTA", (dialog, which) -> {
                    Toast.makeText(this, "Prenotazione confermata", Toast.LENGTH_SHORT).show();
                    navigate("bookings");
                }).show());
        LinearLayout.LayoutParams bookParams = lp(-1, 58);
        bookParams.topMargin = dp(16);
        body.addView(book, bookParams);
        return scroll(body, 22);
    }

    private void addPair(LinearLayout row, String label, String value) {
        LinearLayout pair = column();
        pair.addView(text(label, 13, INK, true), lp(-1, 24));
        pair.addView(valueBox(value, 42), lp(-1, 42));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -1, 1);
        params.rightMargin = dp(10);
        row.addView(pair, params);
    }

    private View bookingsPage() {
        LinearLayout body = column();
        body.addView(title("Prenotazioni"), lp(-1, -2));
        for (int i = 0; i < 3; i++) addBookingCard(body, i);
        return scroll(body, 22);
    }

    private void addBookingCard(LinearLayout parent, int index) {
        String[] names = {"CERAMICA PER TUTTI", "RECITAZIONE", "TREKKING"};
        String[] dates = {"il 10/11/2026 ore 10:30", "il 10/04/2026 ore 19:00", "il 15/05/2026 ore 08:00"};
        String[] places = {"Vietri sul Mare, via Vittorio II, 84019", "Nocera Inferiore, via Canale, 84014", "Cava de' Tirreni, Monte Castello, 84013"};
        String[] durations = {"2 ore", "5 ore", "3 ore"};
        LinearLayout card = column();
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        card.setBackground(shape(WHITE, BORDER, 12));
        card.setElevation(dp(3));
        LinearLayout upper = row();
        upper.setGravity(Gravity.TOP);
        upper.addView(activityPhoto(index), lp(92, 80));
        LinearLayout details = column();
        details.setPadding(dp(12), 0, 0, 0);
        details.addView(text(names[index], 14, INK, true), lp(-1, 30));
        details.addView(text(dates[index], 12, MUTED, false), lp(-1, -2));
        details.addView(text(places[index], 12, MUTED, false), lp(-1, -2));
        details.addView(text("durata: " + durations[index], 12, MUTED, false), lp(-1, -2));
        details.addView(text("numero max di partecipanti: " + (index == 0 ? "10" : index == 1 ? "20" : "15"), 12, MUTED, false), lp(-1, -2));
        upper.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
        card.addView(upper, lp(-1, -2));

        LinearLayout buttons = row();
        TextView remove = dangerAction("ELIMINA", () -> confirm("Vuoi annullare la prenotazione?", () ->
            Toast.makeText(this, "Prenotazione annullata", Toast.LENGTH_SHORT).show()));
        TextView group = softAction("GRUPPO", () -> navigate("participants"));
        buttons.addView(remove, new LinearLayout.LayoutParams(0, dp(42), 1));
        LinearLayout.LayoutParams groupParams = new LinearLayout.LayoutParams(0, dp(42), 1);
        groupParams.leftMargin = dp(10);
        buttons.addView(group, groupParams);
        LinearLayout.LayoutParams buttonsParams = lp(-1, 42);
        buttonsParams.topMargin = dp(12);
        card.addView(buttons, buttonsParams);

        LinearLayout.LayoutParams cardParams = lp(-1, -2);
        cardParams.bottomMargin = dp(15);
        parent.addView(card, cardParams);
    }

    private View participantsPage() {
        LinearLayout body = column();
        body.addView(title("LISTA DEI PARTECIPANTI"), lp(-1, -2));
        LinearLayout table = column();
        table.setBackground(shape(WHITE, BORDER, 4));
        table.setElevation(dp(3));
        LinearLayout header = row();
        header.setBackgroundColor(PALE);
        header.addView(tableCell("NOME", 1, true), new LinearLayout.LayoutParams(0, dp(54), 1));
        header.addView(tableCell("TELEFONO", 1, true), new LinearLayout.LayoutParams(0, dp(54), 1.4f));
        header.addView(tableCell("GRADO DI\nAFFIDABILITÀ", 1, true), new LinearLayout.LayoutParams(0, dp(54), 1.2f));
        table.addView(header);
        String[][] people = {
            {"Marco", "3457765231", "8"}, {"Luca", "3986431267", "10"},
            {"Carlotta", "3326541234", "6"}, {"Gaia", "3234435609", "8"},
            {"Giovanni", "3314527656", "7"}, {"Sonia", "3457765231", "8"},
            {"Carlo", "3986431267", "10"}, {"Fabio", "3326541234", "6"},
            {"Stefano", "3234435609", "8"}
        };
        for (int i = 0; i < people.length; i++) {
            LinearLayout person = row();
            person.setBackgroundColor(i % 2 == 0 ? WHITE : FIELD);
            person.addView(tableCell(people[i][0], 1, false), new LinearLayout.LayoutParams(0, dp(48), 1));
            person.addView(tableCell(people[i][1], 1.4f, false), new LinearLayout.LayoutParams(0, dp(48), 1.4f));
            person.addView(tableCell(people[i][2], 1.2f, false), new LinearLayout.LayoutParams(0, dp(48), 1.2f));
            person.setOnClickListener(view -> navigate("report"));
            table.addView(person);
        }
        body.addView(table, lp(-1, -2));
        TextView report = dangerAction("SEGNALA CLIENTE", () -> navigate("report"));
        LinearLayout.LayoutParams reportParams = lp(-1, 48);
        reportParams.topMargin = dp(16);
        body.addView(report, reportParams);
        return scroll(body, 22);
    }

    private TextView tableCell(String value, float weight, boolean heading) {
        TextView cell = text(value, heading ? 12 : 13, heading ? TEAL : INK, heading);
        cell.setGravity(Gravity.CENTER);
        cell.setPadding(dp(4), dp(4), dp(4), dp(4));
        return cell;
    }

    private View profilePage() {
        LinearLayout body = column();
        TextView heading = text("Profilo", 27, INK, true);
        heading.setGravity(Gravity.CENTER);
        body.addView(heading, lp(-1, 42));

        TextView avatar = text("♙", 44, Color.BLACK, false);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(shape(PALE, BORDER, 40));
        avatar.setElevation(dp(2));
        LinearLayout.LayoutParams avatarParams = lp(64, 64);
        avatarParams.gravity = Gravity.CENTER_HORIZONTAL;
        avatarParams.bottomMargin = dp(14);
        body.addView(avatar, avatarParams);

        body.addView(labeledValue("NUMERO", "352 856 1235", 44), lp(-1, 70));
        LinearLayout surnameLine = row();
        LinearLayout surname = column();
        surname.addView(text("COGNOME", 14, INK, true), lp(-1, 24));
        surname.addView(valueBox("DE FILIPPO", 42), lp(-1, 42));
        surnameLine.addView(surname, new LinearLayout.LayoutParams(0, -2, 1.2f));
        TextView manage = primaryAction("GESTIONE ATTIVITÀ", () -> navigate("organizer"));
        LinearLayout.LayoutParams manageParams = new LinearLayout.LayoutParams(0, dp(42), 1);
        manageParams.leftMargin = dp(8);
        surnameLine.addView(manage, manageParams);
        LinearLayout.LayoutParams surnameParams = lp(-1, 70);
        surnameParams.topMargin = dp(8);
        body.addView(surnameLine, surnameParams);
        LinearLayout nameRow = labeledValue("NOME", "MARCO", 42);
        LinearLayout.LayoutParams nameParams = lp(-1, 70);
        nameParams.topMargin = dp(8);
        body.addView(nameRow, nameParams);
        LinearLayout emailRow = labeledValue("E-MAIL", "marco@gmail.com", 44);
        LinearLayout.LayoutParams emailParams = lp(-1, 70);
        emailParams.topMargin = dp(8);
        body.addView(emailRow, emailParams);

        addProfileAction(body, "MODIFICA PROFILO", PALE, TEAL, () -> navigate("profile-edit"));
        addProfileAction(body, "ELIMINA PROFILO", WHITE, RED, () -> confirm("Eliminare il profilo?", this::showLogin));
        addProfileAction(body, "LOGOUT", WHITE, MUTED, this::showLogin);
        addProfileAction(body, "RICHIESTA ORGANIZZATORE", PALE, TEAL, () -> navigate("organizer-request"));
        return scroll(body, 22);
    }

    private void addProfileAction(LinearLayout body, String label, int fill, int color, Runnable run) {
        TextView action = action(label, fill, color, BORDER, run);
        LinearLayout.LayoutParams params = lp(-1, 50);
        params.topMargin = dp(8);
        body.addView(action, params);
    }

    private View profileEditPage() {
        LinearLayout body = column();
        body.addView(title("Modifica profilo"), lp(-1, -2));
        addField(body, "Nome", "Marco", InputType.TYPE_CLASS_TEXT, 44, 8);
        addField(body, "Cognome", "De Filippo", InputType.TYPE_CLASS_TEXT, 44, 12);
        addField(body, "E-mail", "marco@gmail.com", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, 44, 12);
        addField(body, "Telefono", "352 856 1235", InputType.TYPE_CLASS_PHONE, 44, 12);
        TextView save = primaryAction("CONFERMA", () -> {
            Toast.makeText(this, "Profilo aggiornato", Toast.LENGTH_SHORT).show();
            openApp("profile", false);
        });
        LinearLayout.LayoutParams saveParams = lp(-1, 54);
        saveParams.topMargin = dp(20);
        body.addView(save, saveParams);
        return scroll(body, 22);
    }

    private View organizerRequestPage() {
        LinearLayout body = column();
        body.addView(title("Richiesta Riconoscimento Organizzatore"), lp(-1, -2));
        addField(body, "Nome dell'attività", "Scrivi qui", InputType.TYPE_CLASS_TEXT, 46, 8);
        addField(body, "Tipologia attività", "Scrivi qui", InputType.TYPE_CLASS_TEXT, 46, 12);
        addField(body, "Indirizzo", "es.: Via Roma 13, Roma (RM)", InputType.TYPE_CLASS_TEXT, 46, 12);
        addField(body, "Partita IVA", "Scrivi qui", InputType.TYPE_CLASS_TEXT, 46, 12);
        addField(body, "Descrizione attività", "Scrivi qui", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, 110, 12);
        addField(body, "Documento esercizio commerciale", "📎  aggiungi qui", InputType.TYPE_CLASS_TEXT, 46, 12);
        TextView send = primaryAction("INVIA", () ->
            Toast.makeText(this, "Richiesta inviata", Toast.LENGTH_SHORT).show());
        LinearLayout.LayoutParams sendParams = lp(-1, 54);
        sendParams.topMargin = dp(16);
        body.addView(send, sendParams);
        return scroll(body, 22);
    }

    private View organizerPage() {
        LinearLayout body = column();
        body.addView(title("Gestione attività"), lp(-1, -2));
        TextView add = primaryAction("INSERISCI", () -> navigate("activity-create"));
        body.addView(add, lp(-1, 50));
        for (int i = 0; i < 3; i++) addActivityCard(body, i, true);
        return scroll(body, 22);
    }

    private View activityCreatePage() {
        LinearLayout body = column();
        body.addView(title("Inserisci attività"), lp(-1, -2));
        LinearLayout photoLine = row();
        LinearLayout titleGroup = column();
        titleGroup.addView(text("titolo dell'attività", 14, INK, true), lp(-1, -2));
        EditText activityTitle = input("Scrivi qui", InputType.TYPE_CLASS_TEXT, 52);
        LinearLayout.LayoutParams activityTitleParams = lp(-1, 52);
        activityTitleParams.topMargin = dp(6);
        titleGroup.addView(activityTitle, activityTitleParams);
        photoLine.addView(titleGroup, new LinearLayout.LayoutParams(0, -2, 1));
        TextView photo = text("📎\n📷", 22, MUTED, false);
        photo.setGravity(Gravity.CENTER);
        photo.setBackground(shape(FIELD, BORDER, 8));
        LinearLayout.LayoutParams photoParams = lp(72, 76);
        photoParams.leftMargin = dp(10);
        photoLine.addView(photo, photoParams);
        photoLine.setOnClickListener(view ->
            Toast.makeText(this, "Seleziona una foto dell'attività", Toast.LENGTH_SHORT).show());
        body.addView(photoLine, lp(-1, -2));

        LinearLayout.LayoutParams pair1 = lp(-1, -2);
        pair1.topMargin = dp(8);
        body.addView(fieldPair("costo", "€ 0,00", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL,
            "durata", "0 min", InputType.TYPE_CLASS_NUMBER), pair1);
        LinearLayout.LayoutParams pair2 = lp(-1, -2);
        pair2.topMargin = dp(8);
        body.addView(fieldPair("data & ora", "01/01/2026", InputType.TYPE_CLASS_DATETIME,
            "ora", "00:00", InputType.TYPE_CLASS_DATETIME), pair2);
        LinearLayout.LayoutParams pair3 = lp(-1, -2);
        pair3.topMargin = dp(8);
        body.addView(fieldPair("numero max partecipanti", "Numero da 0 a 100", InputType.TYPE_CLASS_NUMBER,
            "difficoltà fisica", "Scegli", InputType.TYPE_CLASS_TEXT), pair3);
        LinearLayout.LayoutParams accessParams = lp(-1, -2);
        accessParams.topMargin = dp(8);
        body.addView(selectField("caratteristiche di accessibilità",
            new String[]{"Sedia a rotelle", "Ascensore", "Difficoltà motorie", "Sensibilità sensoriali", "Interprete LIS"}, 32), accessParams);

        LinearLayout categories = row();
        categories.addView(selectField("preferenze di socialità",
            new String[]{"Nessuna", "Bassa", "Media", "Alta"}, 32), new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams categoryParams = new LinearLayout.LayoutParams(0, -2, 1);
        categoryParams.leftMargin = dp(8);
        categories.addView(selectField("tipologia attività",
            new String[]{"Arte", "Giochi", "Sport", "Natura", "Cultura"}, 32), categoryParams);
        LinearLayout.LayoutParams technicalParams = new LinearLayout.LayoutParams(0, -2, 1);
        technicalParams.leftMargin = dp(8);
        categories.addView(selectField("difficoltà tecnica",
            new String[]{"Nessuna", "Bassa", "Media", "Alta"}, 32), technicalParams);
        LinearLayout.LayoutParams categoriesParams = lp(-1, -2);
        categoriesParams.topMargin = dp(8);
        body.addView(categories, categoriesParams);
        addCompactField(body, "descrizione attività", "Scrivi qui",
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, 60, 8);
        addCompactField(body, "luogo", "es.: Via Roma 13, Roma (RM)", InputType.TYPE_CLASS_TEXT, 32, 8);
        TextView publish = primaryAction("CONFERMA", () -> {
            Toast.makeText(this, "Attività pubblicata", Toast.LENGTH_SHORT).show();
            openApp("organizer", false);
        });
        LinearLayout.LayoutParams publishParams = lp(-1, 54);
        publishParams.topMargin = dp(12);
        body.addView(publish, publishParams);
        return scroll(body, 22);
    }

    private LinearLayout fieldPair(String label1, String hint1, int type1,
                                   String label2, String hint2, int type2) {
        LinearLayout pair = row();
        LinearLayout first = compactField(label1, hint1, typeFor(type1), 32);
        LinearLayout second = compactField(label2, hint2, typeFor(type2), 32);
        pair.addView(first, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams secondParams = new LinearLayout.LayoutParams(0, -2, 1);
        secondParams.leftMargin = dp(10);
        pair.addView(second, secondParams);
        return pair;
    }

    private LinearLayout compactField(String label, String hint, int inputType, int height) {
        LinearLayout group = column();
        group.addView(text(label, 14, INK, true), lp(-1, -2));
        EditText editText = input(hint, inputType, height);
        LinearLayout.LayoutParams fieldParams = lp(-1, height);
        fieldParams.topMargin = dp(6);
        group.addView(editText, fieldParams);
        return group;
    }

    private void addCompactField(LinearLayout parent, String label, String hint, int type, int height, int top) {
        LinearLayout group = compactField(label, hint, typeFor(type), height);
        LinearLayout.LayoutParams params = lp(-1, -2);
        params.topMargin = dp(top);
        parent.addView(group, params);
    }

    private View reportPage() {
        LinearLayout body = column();
        body.addView(title("Segnalazione Cliente"), lp(-1, -2));
        addField(body, "Titolo attività", "Ceramica per tutti", InputType.TYPE_CLASS_TEXT, 44, 8);
        addField(body, "Nome e cognome del cliente da segnalare", "Marco Rossi", InputType.TYPE_CLASS_TEXT, 44, 12);
        addField(body, "Grado di comportamento", "Media", InputType.TYPE_CLASS_TEXT, 44, 12);
        addField(body, "Descrizione del comportamento", "Descrivi cosa è successo", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, 132, 12);
        TextView send = primaryAction("SEGNALA", () ->
            new AlertDialog.Builder(this).setMessage("Inviare la segnalazione?")
                .setNegativeButton("ANNULLA", null)
                .setPositiveButton("SEGNALA", (dialog, which) -> {
                    Toast.makeText(this, "Segnalazione inviata", Toast.LENGTH_SHORT).show();
                    openApp("bookings", false);
                }).show());
        LinearLayout.LayoutParams sendParams = lp(-1, 54);
        sendParams.topMargin = dp(18);
        body.addView(send, sendParams);
        return scroll(body, 22);
    }

    private void confirm(String message, Runnable confirmed) {
        new AlertDialog.Builder(this).setMessage(message)
            .setNegativeButton("ANNULLA", null)
            .setPositiveButton("CONFERMA", (dialog, which) -> confirmed.run())
            .show();
    }

    @Override
    public void onBackPressed() {
        if (!history.isEmpty()) {
            showContent(history.pop());
        } else if (currentScreen.equals("registration")) {
            showLogin();
        } else if (!currentScreen.equals("home") && !currentScreen.equals("login")) {
            showContent("home");
        } else if (currentScreen.equals("login")) {
            super.onBackPressed();
        } else {
            showLogin();
        }
    }
}
