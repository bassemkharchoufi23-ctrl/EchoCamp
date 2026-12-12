package com.example.ecocamp;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Created by mohamed on 25/02/2018.
 */

public class AssistantActivity extends AppCompatActivity {

    private RecyclerView chatRecyclerView;
    private ChatAdapter chatAdapter;
    private ArrayList<ChatMessage> chatMessages;

    private EditText messageEditText;
    private ImageButton sendButton;

    // Language preference: AR, FR, EN
    private String selectedLanguage = null;

    private DatabaseHelper dbHelper;

    private enum BotState {
        IDLE,
        MAIN_MENU,
        WAITING_SEARCH_KEYWORD,
        WAITING_CAMP_FOR_AVAILABILITY,
        WAITING_DATE_FOR_AVAILABILITY
    }

    private BotState currentState = BotState.IDLE;

    // For availability flow
    private List<CampingSite> availabilityCampList = new ArrayList<>();
    private CampingSite selectedCampForAvailability = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assistant);

        // Initialisation UI
        chatRecyclerView = findViewById(R.id.chat_recycler_view);
        messageEditText = findViewById(R.id.message_edit_text);
        sendButton = findViewById(R.id.send_btn);

        dbHelper = new DatabaseHelper(this);

        chatMessages = new ArrayList<>();
        chatAdapter = new ChatAdapter(chatMessages);
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatRecyclerView.setAdapter(chatAdapter);

        SharedPreferences prefs = getSharedPreferences("ecocampPrefs", MODE_PRIVATE);
        selectedLanguage = prefs.getString("assistantLang", null);

        if (selectedLanguage == null) {
            String welcomeMessageText = "👋 مرحباً بك في EcoCamp!\n" +
                    "👋 Bienvenue sur EcoCamp!\n" +
                    "👋 Welcome to EcoCamp!\n\n" +
                    "1) العربية (Arabic)\n" +
                    "2) Français (French)\n" +
                    "3) English\n\n" +
                    "اكتب رقم اللغة / Entrez le numéro / Type the number:";
            addMessageToChat(welcomeMessageText, false);
            currentState = BotState.IDLE;
        } else {
            // Language already chosen previously
            String greeting;
            if ("AR".equals(selectedLanguage)) {
                greeting = "أهلاً وسهلاً بك في EcoCamp! 👋\n\nكيف يمكنني مساعدتك اليوم؟";
            } else if ("FR".equals(selectedLanguage)) {
                greeting = "Bienvenue sur EcoCamp! 👋\n\nComment puis-je vous aider aujourd'hui?";
            } else {
                greeting = "Welcome to EcoCamp! 👋\n\nHow can I help you today?";
            }
            addMessageToChat(greeting, false);
            showMainMenu();
        }

        sendButton.setOnClickListener(v -> {
            String message = messageEditText.getText().toString().trim();
            if (TextUtils.isEmpty(message)) return;

            // Language selection phase
            if (selectedLanguage == null && ("1".equals(message) || "2".equals(message) || "3".equals(message))) {
                addMessageToChat(message, true);
                handleLanguageSelection(message);
                messageEditText.setText("");
                return;
            }

            // Menu handling
            if (currentState == BotState.MAIN_MENU && message.matches("[0-9]+")) {
                addMessageToChat(message, true);
                handleMenuSelection(message);
                messageEditText.setText("");
                return;
            }

            // Availability: choose camp
            if (currentState == BotState.WAITING_CAMP_FOR_AVAILABILITY && message.matches("[0-9]+")) {
                addMessageToChat(message, true);
                handleAvailabilityCampSelection(message);
                messageEditText.setText("");
                return;
            }

            // Availability: enter date
            if (currentState == BotState.WAITING_DATE_FOR_AVAILABILITY) {
                addMessageToChat(message, true);
                handleAvailabilityDate(message);
                messageEditText.setText("");
                return;
            }

            // Waiting for search keyword
            if (currentState == BotState.WAITING_SEARCH_KEYWORD) {
                addMessageToChat(message, true);
                handleSearchKeywordMessage(message);
                messageEditText.setText("");
                return;
            }

            // Fallback: local response only (no remote AI to keep it simple)
            addMessageToChat(message, true);
            String local = generateLocalResponse(message);
            if (local != null) {
                addMessageToChat(local, false);
            }
            messageEditText.setText("");
        });

        // Configuration de la navigation
        setupNavigation();
    }

    private void handleLanguageSelection(String value) {
        if ("1".equals(value)) {
            selectedLanguage = "AR";
        } else if ("2".equals(value)) {
            selectedLanguage = "FR";
        } else if ("3".equals(value)) {
            selectedLanguage = "EN";
        } else {
            return;
        }

        SharedPreferences prefs = getSharedPreferences("ecocampPrefs", MODE_PRIVATE);
        prefs.edit().putString("assistantLang", selectedLanguage).apply();

        String greeting;
        if ("AR".equals(selectedLanguage)) {
            greeting = "أهلاً وسهلاً بك في EcoCamp! 👋\n\nكيف يمكنني مساعدتك اليوم؟";
        } else if ("FR".equals(selectedLanguage)) {
            greeting = "Bienvenue sur EcoCamp! 👋\n\nComment puis-je vous aider aujourd'hui?";
        } else {
            greeting = "Welcome to EcoCamp! 👋\n\nHow can I help you today?";
        }
        addMessageToChat(greeting, false);
        showMainMenu();
    }

    private void showMainMenu() {
        currentState = BotState.MAIN_MENU;
        StringBuilder sb = new StringBuilder();
        if ("AR".equals(selectedLanguage)) {
            sb.append("القائمة الرئيسية:\n");
            sb.append("1) أماكن تحت 50 دينار\n");
            sb.append("2) الأماكن حسب السعر (تصاعدي)\n");
            sb.append("3) عرض حجوزاتي\n");
            sb.append("4) عرض التعليقات الأخيرة\n");
            sb.append("5) البحث عن مكان معيّن\n");
            sb.append("6) التحقق من توفر تاريخ لحجز مخيم\n");
            sb.append("7) تغيير اللغة\n");
            sb.append("8) الرجوع للقائمة الرئيسية\n\n");
            sb.append("اكتب رقم الخيار:");
        } else if ("FR".equals(selectedLanguage)) {
            sb.append("Menu principal :\n");
            sb.append("1) Lieux à moins de 50 DT\n");
            sb.append("2) Lieux par prix (croissant)\n");
            sb.append("3) Afficher mes réservations\n");
            sb.append("4) Afficher les derniers commentaires\n");
            sb.append("5) Rechercher un lieu\n");
            sb.append("6) Vérifier la disponibilité d'une date\n");
            sb.append("7) Changer de langue\n");
            sb.append("8) Revenir au menu principal\n\n");
            sb.append("Entrez le numéro du choix :");
        } else {
            sb.append("Main menu:\n");
            sb.append("1) Places under 50 DT\n");
            sb.append("2) Places by price (ascending)\n");
            sb.append("3) Show my reservations\n");
            sb.append("4) Show latest comments\n");
            sb.append("5) Search for a place\n");
            sb.append("6) Check date availability for a camp\n");
            sb.append("7) Change language\n");
            sb.append("8) Back to main menu\n\n");
            sb.append("Type option number:");
        }
        addMessageToChat(sb.toString(), false);
    }

    private void handleMenuSelection(String value) {
        switch (value) {
            case "1":
                handlePlacesUnder50();
                break;
            case "2":
                handlePlacesByPriceAsc();
                break;
            case "3":
                handleShowMyReservations();
                break;
            case "4":
                handleShowLastComments();
                break;
            case "5":
                handleAskSearchKeyword();
                break;
            case "6":
                startAvailabilityFlow();
                break;
            case "7":
                selectedLanguage = null;
                SharedPreferences prefs = getSharedPreferences("ecocampPrefs", MODE_PRIVATE);
                prefs.edit().remove("assistantLang").apply();

                String welcomeMessageText = "👋 مرحباً بك في EcoCamp!\n" +
                        "👋 Bienvenue sur EcoCamp!\n" +
                        "👋 Welcome to EcoCamp!\n\n" +
                        "1) العربية (Arabic)\n" +
                        "2) Français (French)\n" +
                        "3) English\n\n" +
                        "اكتب رقم اللغة / Entrez le numéro / Type the number:";
                addMessageToChat(welcomeMessageText, false);
                currentState = BotState.IDLE;
                break;
            case "8":
                showMainMenu();
                break;
            default:
                if ("AR".equals(selectedLanguage)) {
                    addMessageToChat("خيار غير صالح. الرجاء اختيار رقم من 1 إلى 8.", false);
                } else if ("FR".equals(selectedLanguage)) {
                    addMessageToChat("Choix invalide. Veuillez choisir un numéro entre 1 et 8.", false);
                } else {
                    addMessageToChat("Invalid choice. Please choose a number from 1 to 8.", false);
                }
                showMainMenu();
                break;
        }
    }

    private void startAvailabilityFlow() {
        availabilityCampList.clear();
        availabilityCampList.addAll(dbHelper.getAllCampingSites());

        if (availabilityCampList.isEmpty()) {
            if ("AR".equals(selectedLanguage)) {
                addMessageToChat("لا توجد مخيمات حالياً.", false);
            } else if ("FR".equals(selectedLanguage)) {
                addMessageToChat("Aucun camping pour le moment.", false);
            } else {
                addMessageToChat("No camps available at the moment.", false);
            }
            showMainMenu();
            return;
        }

        StringBuilder sb = new StringBuilder();
        if ("AR".equals(selectedLanguage)) {
            sb.append("اختر رقم المخيم للتحقق من التوفر:\n");
        } else if ("FR".equals(selectedLanguage)) {
            sb.append("Choisissez un camping pour vérifier la disponibilité :\n");
        } else {
            sb.append("Choose a camping to check availability:\n");
        }

        int i = 1;
        for (CampingSite c : availabilityCampList) {
            sb.append(i++).append(") ").append(c.getName()).append(" - ").append(c.getPrice()).append(" DT\n");
        }
        sb.append("\n");
        if ("AR".equals(selectedLanguage)) {
            sb.append("اكتب رقم المخيم:");
        } else if ("FR".equals(selectedLanguage)) {
            sb.append("Entrez le numéro du camping:");
        } else {
            sb.append("Enter the camp number:");
        }
        addMessageToChat(sb.toString(), false);
        currentState = BotState.WAITING_CAMP_FOR_AVAILABILITY;
    }

    private void handleAvailabilityCampSelection(String value) {
        try {
            int idx = Integer.parseInt(value) - 1;
            if (idx < 0 || idx >= availabilityCampList.size()) {
                if ("AR".equals(selectedLanguage)) {
                    addMessageToChat("رقم غير صالح. الرجاء اختيار رقم بين 1 و " + availabilityCampList.size(), false);
                } else if ("FR".equals(selectedLanguage)) {
                    addMessageToChat("Numéro invalide. Veuillez choisir un numéro entre 1 et " + availabilityCampList.size(), false);
                } else {
                    addMessageToChat("Invalid number. Please choose a number between 1 and " + availabilityCampList.size(), false);
                }
                return;
            }
            selectedCampForAvailability = availabilityCampList.get(idx);
        } catch (NumberFormatException e) {
            if ("AR".equals(selectedLanguage)) {
                addMessageToChat("رقم غير صالح. الرجاء إدخال رقم فقط.", false);
            } else if ("FR".equals(selectedLanguage)) {
                addMessageToChat("Numéro invalide. Veuillez entrer un nombre uniquement.", false);
            } else {
                addMessageToChat("Invalid number. Please enter a number only.", false);
            }
            return;
        }

        currentState = BotState.WAITING_DATE_FOR_AVAILABILITY;
        if ("AR".equals(selectedLanguage)) {
            addMessageToChat("تم اختيار مخيم: " + selectedCampForAvailability.getName() + "\n\nاكتب التاريخ بصيغة dd/MM/yyyy (مثال: 25/08/2025):", false);
        } else if ("FR".equals(selectedLanguage)) {
            addMessageToChat("Camping sélectionné: " + selectedCampForAvailability.getName() + "\n\nEntrez la date au format dd/MM/yyyy (ex: 25/08/2025) :", false);
        } else {
            addMessageToChat("Selected camp: " + selectedCampForAvailability.getName() + "\n\nEnter date as dd/MM/yyyy (e.g. 25/08/2025):", false);
        }
    }

    private void handleAvailabilityDate(String dateStr) {
        if (selectedCampForAvailability == null) {
            currentState = BotState.MAIN_MENU;
            showMainMenu();
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        Date date;
        try {
            date = sdf.parse(dateStr);
            if (date == null) throw new ParseException("null", 0);

            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            Calendar selectedDate = Calendar.getInstance();
            selectedDate.setTime(date);
            selectedDate.set(Calendar.HOUR_OF_DAY, 0);
            selectedDate.set(Calendar.MINUTE, 0);
            selectedDate.set(Calendar.SECOND, 0);
            selectedDate.set(Calendar.MILLISECOND, 0);

            if (selectedDate.before(today)) {
                if ("AR".equals(selectedLanguage)) {
                    addMessageToChat("لا يمكن التحقق من توفر تاريخ مضى. الرجاء اختيار تاريخ من اليوم فصاعداً.", false);
                } else if ("FR".equals(selectedLanguage)) {
                    addMessageToChat("Impossible de vérifier la disponibilité d'une date passée. Veuillez choisir une date à partir d'aujourd'hui.", false);
                } else {
                    addMessageToChat("Cannot check availability for past dates. Please choose a date from today onwards.", false);
                }
                showMainMenu();
                return;
            }

        } catch (ParseException e) {
            if ("AR".equals(selectedLanguage)) {
                addMessageToChat("صيغة التاريخ غير صحيحة. استعمل dd/MM/yyyy (مثال: 25/08/2025).", false);
            } else if ("FR".equals(selectedLanguage)) {
                addMessageToChat("Format de date invalide. Utilisez dd/MM/yyyy (ex: 25/08/2025).", false);
            } else {
                addMessageToChat("Invalid date format. Please use dd/MM/yyyy (e.g. 25/08/2025).", false);
            }
            return;
        }

        boolean reserved = dbHelper.isCampReserved(selectedCampForAvailability.getName(), dateStr);

        if (!reserved) {
            if ("AR".equals(selectedLanguage)) {
                addMessageToChat("✅ التاريخ متاح!\nيمكنك الحجز يوم " + dateStr + " في " + selectedCampForAvailability.getName() + ".\nالسعر: " + selectedCampForAvailability.getPrice() + " دينار", false);
            } else if ("FR".equals(selectedLanguage)) {
                addMessageToChat("✅ La date est disponible!\nVous pouvez réserver le " + dateStr + " à " + selectedCampForAvailability.getName() + ".\nPrix: " + selectedCampForAvailability.getPrice() + " DT", false);
            } else {
                addMessageToChat("✅ The date is available!\nYou can book on " + dateStr + " at " + selectedCampForAvailability.getName() + ".\nPrice: " + selectedCampForAvailability.getPrice() + " DT", false);
            }
        } else {
            if ("AR".equals(selectedLanguage)) {
                addMessageToChat("❌ عذراً، هذا التاريخ محجوز بالفعل.", false);
            } else if ("FR".equals(selectedLanguage)) {
                addMessageToChat("❌ Désolé, cette date est déjà réservée.", false);
            } else {
                addMessageToChat("❌ Sorry, this date is already reserved.", false);
            }

            Calendar cal = Calendar.getInstance();
            cal.setTime(date);

            StringBuilder sb = new StringBuilder();
            int suggested = 0;
            int daysToCheck = 30;
            int daysChecked = 0;

            while (suggested < 3 && daysChecked < daysToCheck) {
                cal.add(Calendar.DAY_OF_MONTH, 1);
                daysChecked++;
                String altDateStr = sdf.format(cal.getTime());
                boolean altReserved = dbHelper.isCampReserved(selectedCampForAvailability.getName(), altDateStr);
                if (!altReserved) {
                    sb.append("- ").append(altDateStr).append("\n");
                    suggested++;
                }
            }

            if (sb.length() > 0) {
                if ("AR".equals(selectedLanguage)) {
                    addMessageToChat("تواريخ مقترحة متاحة لنفس المخيم:\n" + sb.toString(), false);
                } else if ("FR".equals(selectedLanguage)) {
                    addMessageToChat("Voici quelques dates disponibles pour le même camping :\n" + sb.toString(), false);
                } else {
                    addMessageToChat("Here are some available dates for the same camp:\n" + sb.toString(), false);
                }
            } else {
                if ("AR".equals(selectedLanguage)) {
                    addMessageToChat("لا توجد تواريخ متاحة خلال الـ30 يوماً القادمة لهذا المخيم.", false);
                } else if ("FR".equals(selectedLanguage)) {
                    addMessageToChat("Aucune date disponible dans les 30 prochains jours pour ce camping.", false);
                } else {
                    addMessageToChat("No available dates in the next 30 days for this camp.", false);
                }
            }
        }

        currentState = BotState.MAIN_MENU;
        showMainMenu();
    }

    private void handlePlacesUnder50() {
        List<CampingSite> list;
        try {
            list = dbHelper.getAllCampingSites();
        } catch (Exception e) {
            if ("AR".equals(selectedLanguage)) {
                addMessageToChat("حدث خطأ أثناء تحميل المخيمات.", false);
            } else if ("FR".equals(selectedLanguage)) {
                addMessageToChat("Erreur lors du chargement des campings.", false);
            } else {
                addMessageToChat("Error loading camps.", false);
            }
            return;
        }

        StringBuilder sb = new StringBuilder();
        double max = 50.0;
        int count = 0;

        for (CampingSite c : list) {
            if (c.getPrice() <= max) {
                sb.append("- ").append(c.getName()).append(" : ").append(c.getPrice()).append(" DT\n");
                count++;
            }
        }

        if (sb.length() == 0) {
            if ("AR".equals(selectedLanguage)) {
                sb.append("لا توجد أماكن أقل من 50 دينار حالياً.");
            } else if ("FR".equals(selectedLanguage)) {
                sb.append("Aucun lieu à moins de 50 DT pour le moment.");
            } else {
                sb.append("No places under 50 DT at the moment.");
            }
        } else {
            String header;
            if ("AR".equals(selectedLanguage)) {
                header = "الأماكن تحت 50 دينار (" + count + " مخيم):\n";
            } else if ("FR".equals(selectedLanguage)) {
                header = "Lieux à moins de 50 DT (" + count + " campings):\n";
            } else {
                header = "Places under 50 DT (" + count + " camps):\n";
            }
            sb.insert(0, header);
        }
        addMessageToChat(sb.toString(), false);
    }

    private void handlePlacesByPriceAsc() {
        List<CampingSite> list;
        try {
            list = dbHelper.getAllCampingSites();
            list.sort((c1, c2) -> Double.compare(c1.getPrice(), c2.getPrice()));
        } catch (Exception e) {
            if ("AR".equals(selectedLanguage)) {
                addMessageToChat("حدث خطأ أثناء تحميل المخيمات.", false);
            } else if ("FR".equals(selectedLanguage)) {
                addMessageToChat("Erreur lors du chargement des campings.", false);
            } else {
                addMessageToChat("Error loading camps.", false);
            }
            return;
        }

        StringBuilder sb = new StringBuilder();
        if (list.isEmpty()) {
            if ("AR".equals(selectedLanguage)) {
                sb.append("لا توجد مخيمات حالياً.");
            } else if ("FR".equals(selectedLanguage)) {
                sb.append("Aucun camping trouvé.");
            } else {
                sb.append("No camping found.");
            }
        } else {
            String header;
            if ("AR".equals(selectedLanguage)) {
                header = "المخيمات حسب السعر (من الأقل إلى الأعلى):\n";
            } else if ("FR".equals(selectedLanguage)) {
                header = "Campings par prix (du moins cher au plus cher):\n";
            } else {
                header = "Camps by price (lowest to highest):\n";
            }
            sb.append(header);

            for (CampingSite c : list) {
                sb.append("- ").append(c.getName()).append(" : ").append(c.getPrice()).append(" DT\n");
            }
        }
        addMessageToChat(sb.toString(), false);
    }

    private void handleShowMyReservations() {
        SharedPreferences prefs = getSharedPreferences("ecocampPrefs", MODE_PRIVATE);
        String email = prefs.getString("userEmail", null);
        if (email == null || email.isEmpty()) {
            if ("AR".equals(selectedLanguage)) {
                addMessageToChat("لم يتم العثور على بريدك الإلكتروني. يرجى تسجيل الدخول أولاً.", false);
            } else if ("FR".equals(selectedLanguage)) {
                addMessageToChat("Impossible de trouver votre email. Veuillez vous connecter.", false);
            } else {
                addMessageToChat("Could not find your email. Please log in first.", false);
            }
            return;
        }

        List<Reservation> res = dbHelper.getUserReservationsList(email);
        if (res == null || res.isEmpty()) {
            if ("AR".equals(selectedLanguage)) {
                addMessageToChat("لا توجد حجوزات حالياً.", false);
            } else if ("FR".equals(selectedLanguage)) {
                addMessageToChat("Aucune réservation pour le moment.", false);
            } else {
                addMessageToChat("No reservations at the moment.", false);
            }
            return;
        }

        StringBuilder sb = new StringBuilder();
        String header;
        if ("AR".equals(selectedLanguage)) {
            header = "حجوزاتك (" + res.size() + "):\n";
        } else if ("FR".equals(selectedLanguage)) {
            header = "Vos réservations (" + res.size() + "):\n";
        } else {
            header = "Your reservations (" + res.size() + "):\n";
        }
        sb.append(header);

        int i = 1;
        for (Reservation r : res) {
            sb.append(i++).append(") ")
                    .append(r.getCampName())
                    .append(" - ")
                    .append(r.getDate())
                    .append(" - ");

            String status = r.getStatus();
            String statusText;
            if ("AR".equals(selectedLanguage)) {
                switch(status) {
                    case "pending": statusText = "قيد الانتظار"; break;
                    case "accepted": statusText = "مقبول"; break;
                    case "rejected": statusText = "مرفوض"; break;
                    case "confirmed": statusText = "مؤكد"; break;
                    default: statusText = status;
                }
            } else if ("FR".equals(selectedLanguage)) {
                switch(status) {
                    case "pending": statusText = "en attente"; break;
                    case "accepted": statusText = "accepté"; break;
                    case "rejected": statusText = "refusé"; break;
                    case "confirmed": statusText = "confirmé"; break;
                    default: statusText = status;
                }
            } else {
                statusText = status;
            }

            sb.append(statusText).append("\n");
        }
        addMessageToChat(sb.toString(), false);
    }

    private void handleShowLastComments() {
        StringBuilder sb = new StringBuilder();
        Cursor cursor = null;
        try {
            cursor = dbHelper.getComments();

            if (cursor != null && cursor.moveToFirst()) {
                List<String[]> commentsList = new ArrayList<>();

                do {
                    String email = "";
                    String comment = "";
                    int rating = 0;
                    String campName = "";

                    int emailIndex = cursor.getColumnIndex("userEmail");
                    if (emailIndex >= 0) email = cursor.getString(emailIndex);

                    int commentIndex = cursor.getColumnIndex("comment");
                    if (commentIndex >= 0) comment = cursor.getString(commentIndex);

                    int ratingIndex = cursor.getColumnIndex("rating");
                    if (ratingIndex >= 0) rating = cursor.getInt(ratingIndex);

                    int campIndex = cursor.getColumnIndex("campName");
                    if (campIndex >= 0) campName = cursor.getString(campIndex);

                    commentsList.add(new String[]{email, comment, String.valueOf(rating), campName});

                } while (cursor.moveToNext());

                if (commentsList.isEmpty()) {
                    if ("AR".equals(selectedLanguage)) {
                        sb.append("لا توجد تعليقات حالياً.");
                    } else if ("FR".equals(selectedLanguage)) {
                        sb.append("Aucun commentaire pour le moment.");
                    } else {
                        sb.append("No comments yet.");
                    }
                } else {
                    String header;
                    if ("AR".equals(selectedLanguage)) {
                        header = "آخر التعليقات (" + Math.min(10, commentsList.size()) + "):\n";
                    } else if ("FR".equals(selectedLanguage)) {
                        header = "Derniers commentaires (" + Math.min(10, commentsList.size()) + "):\n";
                    } else {
                        header = "Latest comments (" + Math.min(10, commentsList.size()) + "):\n";
                    }
                    sb.append(header);

                    int startIndex = Math.max(0, commentsList.size() - 10);
                    for (int i = startIndex; i < commentsList.size(); i++) {
                        String[] commentData = commentsList.get(i);
                        sb.append("- ").append(commentData[0]);

                        if (Integer.parseInt(commentData[2]) > 0) {
                            StringBuilder stars = new StringBuilder();
                            int ratingVal = Integer.parseInt(commentData[2]);
                            for (int j = 0; j < 5; j++) {
                                stars.append(j < ratingVal ? "★" : "☆");
                            }
                            sb.append(" (").append(stars).append(")");
                        }
                        sb.append(": ").append(commentData[1]);

                        if (commentData[3] != null && !commentData[3].isEmpty()) {
                            sb.append(" [").append(commentData[3]).append("]");
                        }
                        sb.append("\n");
                    }
                }
            } else {
                if ("AR".equals(selectedLanguage)) {
                    sb.append("لا توجد تعليقات حالياً.");
                } else if ("FR".equals(selectedLanguage)) {
                    sb.append("Aucun commentaire pour le moment.");
                } else {
                    sb.append("No comments yet.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            if ("AR".equals(selectedLanguage)) {
                sb.append("حدث خطأ أثناء تحميل التعليقات.");
            } else if ("FR".equals(selectedLanguage)) {
                sb.append("Erreur lors du chargement des commentaires.");
            } else {
                sb.append("Error loading comments.");
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        addMessageToChat(sb.toString(), false);
    }

    private void handleAskSearchKeyword() {
        currentState = BotState.WAITING_SEARCH_KEYWORD;
        if ("AR".equals(selectedLanguage)) {
            addMessageToChat("اكتب كلمة للبحث عن مكان:", false);
        } else if ("FR".equals(selectedLanguage)) {
            addMessageToChat("Entrez un mot pour rechercher un lieu :", false);
        } else {
            addMessageToChat("Type a word to search for a place:", false);
        }
    }

    private void handleSearchKeywordMessage(String keyword) {
        List<CampingSite> list;
        try {
            list = dbHelper.searchCampingSitesByName(keyword);
        } catch (Exception e) {
            if ("AR".equals(selectedLanguage)) {
                addMessageToChat("حدث خطأ أثناء البحث.", false);
            } else if ("FR".equals(selectedLanguage)) {
                addMessageToChat("Erreur lors de la recherche.", false);
            } else {
                addMessageToChat("Error during search.", false);
            }
            currentState = BotState.MAIN_MENU;
            showMainMenu();
            return;
        }

        if (list == null || list.isEmpty()) {
            if ("AR".equals(selectedLanguage)) {
                addMessageToChat("لا يوجد مكان مطابق لكلمة '" + keyword + "'.", false);
            } else if ("FR".equals(selectedLanguage)) {
                addMessageToChat("Aucun lieu trouvé pour '" + keyword + "'.", false);
            } else {
                addMessageToChat("No place found for '" + keyword + "'.", false);
            }
        } else {
            StringBuilder sb = new StringBuilder();
            String header;
            if ("AR".equals(selectedLanguage)) {
                header = "نتائج البحث لكلمة '" + keyword + "' (" + list.size() + " نتائج):\n";
            } else if ("FR".equals(selectedLanguage)) {
                header = "Résultats de recherche pour '" + keyword + "' (" + list.size() + " résultats):\n";
            } else {
                header = "Search results for '" + keyword + "' (" + list.size() + " results):\n";
            }
            sb.append(header);

            for (CampingSite c : list) {
                sb.append("- ").append(c.getName()).append(" : ").append(c.getPrice()).append(" DT\n");
            }
            addMessageToChat(sb.toString(), false);
        }
        currentState = BotState.MAIN_MENU;
        showMainMenu();
    }

    /**
     * Detect device language
     */
    private String getDeviceLanguage() {
        String language = getResources().getConfiguration().getLocales().get(0).getLanguage();

        if (language.startsWith("ar")) {
            return "AR";
        } else if (language.startsWith("fr")) {
            return "FR";
        } else {
            return "EN";
        }
    }

    /**
     * Detect message language
     */
    private String detectLanguage(String message) {
        String lower = message.toLowerCase().trim();

        if (lower.matches(".*[\\u0600-\\u06FF].*")) {
            return "AR";
        }
        else if (lower.contains("bonjour") || lower.contains("réservation") ||
                lower.contains("prix") || lower.contains("disponible")) {
            return "FR";
        }
        else {
            return selectedLanguage != null ? selectedLanguage : "EN";
        }
    }

    private void setupNavigation() {
        NavigationHelper.setupNavigation(this, R.id.imgAI);
    }

    private void addMessageToChat(String message, boolean isUser) {
        chatMessages.add(new ChatMessage(message, isUser));
        chatAdapter.notifyItemInserted(chatMessages.size() - 1);
        chatRecyclerView.scrollToPosition(chatMessages.size() - 1);
    }

    private String generateLocalResponse(String message) {
        String lower = message.toLowerCase();
        String response = null;

        if (selectedLanguage != null) {
            if ("AR".equals(selectedLanguage)) {
                if (lower.contains("مرحبا") || lower.contains("أهلا") || lower.contains("سلام")) {
                    response = "مرحباً بك! أنا مساعد EcoCamp. كيف يمكنني مساعدتك اليوم؟";
                } else if (lower.contains("شكرا") || lower.contains("مشكور")) {
                    response = "العفو! لا تتردد في سؤالي إذا كان لديك أي استفسارات أخرى 😊";
                } else {
                    response = "لم أفهم سؤالك جيداً. هل يمكنك إعادة صياغته؟";
                }
            } else if ("FR".equals(selectedLanguage)) {
                if (lower.contains("bonjour") || lower.contains("salut") || lower.contains("hello")) {
                    response = "Bonjour ! Je suis votre assistant EcoCamp. Comment puis-je vous aider ?";
                } else if (lower.contains("merci") || lower.contains("thanks")) {
                    response = "Avec plaisir ! N'hésitez pas si vous avez d'autres questions 😊";
                } else {
                    response = "Je ne comprends pas très bien. Pouvez-vous reformuler votre question ?";
                }
            } else {
                if (lower.contains("hello") || lower.contains("hi") || lower.contains("hey")) {
                    response = "Hello! I'm your EcoCamp assistant. How can I help you today?";
                } else if (lower.contains("thank") || lower.contains("thanks")) {
                    response = "You're welcome! Feel free to ask if you have any other questions 😊";
                } else {
                    response = "I didn't quite understand your question. Could you rephrase it?";
                }
            }
        } else {
            response = "Please select a language first by typing 1, 2, or 3.";
        }

        return response;
    }
}