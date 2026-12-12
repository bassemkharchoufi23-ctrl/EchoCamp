package com.example.ecocamp;

import android.content.Context;
import android.database.Cursor;
import java.util.List;
import java.util.ArrayList;

public class AIService {

    private static DatabaseHelper dbHelper;

    public interface AIResponseCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    public interface QuickRepliesCallback {
        void onSuccess(String response, List<String> quickReplies, List<String> quickReplyValues);
        void onError(String error);
    }

    public static void askAI(String message, String language, Context context, AIResponseCallback callback) {
        // Initialize database helper if needed
        if (dbHelper == null) {
            dbHelper = new DatabaseHelper(context);
        }

        // Generate response with specified language
        String response = generateSmartResponse(message, language, context);
        callback.onSuccess(response);
    }

    /**
     * Ask AI with quick replies support and language
     */
    public static void askAIWithQuickReplies(String message, String language, Context context, QuickRepliesCallback callback) {
        // Initialize database helper if needed
        if (dbHelper == null) {
            dbHelper = new DatabaseHelper(context);
        }

        // Generate response with quick replies
        String lower = message.toLowerCase().trim();

        // Check if it's a camping list request
        if (lower.contains("camping") || lower.contains("حجز") || lower.contains("campsite")) {
            List<String> quickReplies = new ArrayList<>();
            List<String> quickReplyValues = new ArrayList<>();
            String response = getCampingsInfoWithQuickReplies(language, quickReplies, quickReplyValues);
            callback.onSuccess(response, quickReplies, quickReplyValues);
        } else {
            // Normal response without quick replies
            String response = generateSmartResponse(message, language, context);
            callback.onSuccess(response, new ArrayList<>(), new ArrayList<>());
        }
    }

    /**
     * Generate smart responses based on database queries with specified language
     */
    private static String generateSmartResponse(String message, String language, Context context) {
        String lower = message.toLowerCase().trim();
        
        // Log user action
        String userId = dbHelper.getUserEmail(); 
        if (userId != null) {
             dbHelper.logAction(userId, "CHAT_QUERY", message);
        }

        // Use provided language or detect
        if (language == null) {
            language = detectLanguage(lower);
        }

        // 1. Advanced Search (Availability)
        if (lower.contains("disponible") || lower.contains("available") || lower.contains("متاح") || lower.contains("date") || lower.contains("today")) {
            // Check for specific date pattern (dd/MM/yyyy) or keywords like "today", "demain" if we had a date parser
            // For now, assuming "today" or generic inquiry
             // In a real app, parse date from message
             String targetDate = "01/01/2025"; // Mock date or parse
             List<CampingSite> available = dbHelper.getAvailableCamps(targetDate);
             return formatCampingList(available, language, "Disponibilité:");
        }

        // 2. Recommendations (Best Rated)
        if (lower.contains("suggestion") || lower.contains("recommend") || lower.contains("best") || lower.contains("mieux") || lower.contains("afdal") || lower.contains("أفضل")) {
            List<CampingSite> top = dbHelper.getTopRatedCamps();
            if (top.isEmpty()) return "No recommendations found."; 
            CampingSite best = top.get(0);
            return formatCampingDetails(best, language);
        }

        // 3. Comparison (Compare A vs B)
        if (lower.contains("compare") || lower.contains("vs") || lower.contains("mieux que") || lower.contains("better than")) {
            // Simplified: compare first two camps
            List<CampingSite> all = dbHelper.getAllCampingSites();
            if (all.size() >= 2) {
                CampingSite c1 = all.get(0);
                CampingSite c2 = all.get(1);
                return "Comparaison:\n" + 
                       c1.getName() + ": " + c1.getPrice() + " DT\n" +
                       c2.getName() + ": " + c2.getPrice() + " DT\n";
            }
        }
        
        // 4. User Profile (My Bookings)
        if (lower.contains("mes réservations") || lower.contains("my bookings") || lower.contains("حجوزاتي")) {
             if (userId == null) return "Veuillez vous connecter.";
             List<Reservation> userRes = dbHelper.getUserReservationsList(userId);
             if (userRes.isEmpty()) return "Aucune réservation trouvée.";
             StringBuilder sb = new StringBuilder("Vos réservations:\n");
             for (Reservation r : userRes) {
                 sb.append("- ").append(r.getCampName()).append(" le ").append(r.getDate()).append(" (").append(r.getStatus()).append(")\n");
             }
             return sb.toString();
        }

        // 5. History / Logs
        if (lower.contains("historique") || lower.contains("history") || lower.contains("sijil") || lower.contains("سجل")) {
             if (userId == null) return "Veuillez vous connecter.";
             List<String> logs = dbHelper.getLogs(userId);
             if (logs.isEmpty()) return "Historique vide.";
             StringBuilder sb = new StringBuilder("Historique récent:\n");
             for (int i=0; i<Math.min(logs.size(), 5); i++) {
                 sb.append("- ").append(logs.get(i)).append("\n");
             }
             return sb.toString();
        }
        
        // 8. Analytics
        if (lower.contains("stat") || lower.contains("count") || lower.contains("nombre") || lower.contains("عدد")) {
            int count = dbHelper.getBookingCount("any");
            return "Nombre total de réservations: " + count;
        }

        // 10. Price Filter
        if (lower.contains("prix <") || lower.contains("price <") || lower.contains("less than") || lower.contains("moins de")) {
            // Mock parsing "80"
            double budget = 100.0; // Default or parse
            try {
                String num = lower.replaceAll("[^0-9.]", "");
                if (!num.isEmpty()) budget = Double.parseDouble(num);
            } catch(Exception e){}
            List<CampingSite> budgetCamps = dbHelper.getCampsByBudget(budget);
            return formatCampingList(budgetCamps, language, "Campings < " + budget + " DT:");
        }

        // 6. FAQ
        String faqAns = dbHelper.getFaqAnswer(lower);
        if (faqAns != null) {
            return "FAQ: " + faqAns;
        }

        // Check if message contains camping number (1, 2, 3, etc.)
        int campingNumber = extractCampingNumber(message);
        if (campingNumber > 0) {
            return getCampingDetailsByNumber(campingNumber, language);
        }

        // Greetings
        if (lower.contains("bonjour") || lower.contains("salut") || lower.contains("hello") || lower.contains("hi") ||
            lower.contains("السلام") || lower.contains("مرحبا") || lower.contains("صباح")) {
            return getGreeting(language);
        }

        // Questions about camping availability and details
        if (lower.contains("camping") || lower.contains("camp") || lower.contains("حجز") || lower.contains("حجوز") ||
            lower.contains("campsite") || lower.contains("site")) {
            return getCampingsInfo(language);
        }
        
        // Questions about reviews
        if (lower.contains("avis") || lower.contains("review") || lower.contains("rating")) {
             return getReviewsAndRatings(language);
        }

        // Contact info
        if (lower.contains("contact") || lower.contains("téléphone") || lower.contains("email") || lower.contains("adresse") ||
            lower.contains("phone") || lower.contains("call") || lower.contains("address")) {
            return getContactInfo(language);
        }

        // Default
        if (lower.isEmpty()) {
            return getDefaultMessage(language);
        } else {
            return getUnknownMessage(language, message);
        }
    }
    
    // Helper to format camping list
    private static String formatCampingList(List<CampingSite> list, String lang, String title) {
        StringBuilder sb = new StringBuilder(title + "\n");
        if (list.isEmpty()) return title + " Aucun.";
        for(CampingSite c : list) {
            sb.append("- ").append(c.getName()).append(" (").append(c.getPrice()).append(" DT)\n");
        }
        return sb.toString();
    }
    
    // Helper to format details
    private static String formatCampingDetails(CampingSite c, String lang) {
        return "Camping: " + c.getName() + "\nPrix: " + c.getPrice() + " DT";
    }

    /**
     * Detect user's language (EN, FR, AR)
     */
    private static String detectLanguage(String lower) {
        if (lower.matches(".*[\\u0600-\\u06FF].*")) { // Arabic characters
            return "AR";
        } else if (lower.contains("bonjour") || lower.contains("réservation") || lower.contains("prix") ||
                   lower.contains("disponible") || lower.contains("comment")) {
            return "FR";
        } else {
            return "EN";
        }
    }

    // Language-specific response methods
    private static String getGreeting(String lang) {
        if (lang.equals("AR")) {
            return "مرحباً 👋 ! أنا مساعدك في EcoCamp. يمكنني مساعدتك مع :\n✓ الحجوزات (حجز 1, حجز 2, إلخ)\n✓ الأسعار\n✓ الآراء والتقييمات\n✓ الحجوزات المتاحة\n✓ الأنشطة والمعدات";
        } else if (lang.equals("FR")) {
            return "Bonjour ! 👋 Je suis votre assistant EcoCamp. Je peux vous aider avec :\n✓ Réservations (camping 1, camping 2, etc.)\n✓ Tarifs\n✓ Avis et évaluations\n✓ Disponibilité\n✓ Activités";
        } else {
            return "Hello! 👋 I'm your EcoCamp assistant. I can help you with:\n✓ Reservations (camping 1, camping 2, etc.)\n✓ Prices\n✓ Reviews & ratings\n✓ Availability\n✓ Activities";
        }
    }

    private static String getReservationInfo(String lang, String campings) {
        if (lang.equals("AR")) {
            return "📅 لحجز أحد الحجوزات :\n1. اذهب إلى تاب 'الحجوزات'\n2. اختر الحجز\n3. حدد التواريخ\n4. اؤكد\n\nالحجوزات المتاحة :\n" + campings;
        } else if (lang.equals("FR")) {
            return "📅 Pour réserver un camping :\n1. Allez dans l'onglet 'Réservation'\n2. Choisissez le camping\n3. Sélectionnez les dates\n4. Confirmez\n\nCampings disponibles :\n" + campings;
        } else {
            return "📅 To make a reservation:\n1. Go to 'Reservations' tab\n2. Choose a camping\n3. Select your dates\n4. Confirm\n\nAvailable campings:\n" + campings;
        }
    }

    private static String getAvailabilityInfo(String lang) {
        if (lang.equals("AR")) {
            return "📅 حالة الحجوزات :\n" + getAvailabilityStatus(lang);
        } else if (lang.equals("FR")) {
            return "📅 Disponibilité des campings :\n" + getAvailabilityStatus(lang);
        } else {
            return "📅 Camping Availability:\n" + getAvailabilityStatus(lang);
        }
    }

    private static String getPriceInfo(String lang) {
        if (lang.equals("AR")) {
            return "💰 الأسعار :\n" + getCampingPrices(lang);
        } else if (lang.equals("FR")) {
            return "💰 Nos tarifs :\n" + getCampingPrices(lang);
        } else {
            return "💰 Our Prices:\n" + getCampingPrices(lang);
        }
    }

    private static String getContactInfo(String lang) {
        if (lang.equals("AR")) {
            return "📞 تواصل معنا :\n📱 الهاتف : 70 123 456\n📧 البريد : contact@EcoCamp.tn\n📍 العنوان : تونس، تونسيا\n🕐 الساعات: 9 ص - 6 م";
        } else if (lang.equals("FR")) {
            return "📞 Contactez-nous :\n📱 Téléphone : 70 123 456\n📧 Email : contact@EcoCamp.tn\n📍 Adresse : Tunis, Tunisie\n🕐 Horaires: 9h - 18h";
        } else {
            return "📞 Contact Us:\n📱 Phone: 70 123 456\n📧 Email: contact@EcoCamp.tn\n📍 Address: Tunis, Tunisia\n🕐 Hours: 9am - 6pm";
        }
    }

    private static String getWeatherInfo(String lang) {
        if (lang.equals("AR")) {
            return "🌤️ الطقس في تونس :\n• الشمال : معتدل، 15-25°C\n• الجنوب : حار وجاف، 25-35°C\n• أفضل فترة : أبريل-مايو وسبتمبر-أكتوبر";
        } else if (lang.equals("FR")) {
            return "🌤️ La météo en Tunisie :\n• Nord : tempéré, 15-25°C\n• Sud : chaud et sec, 25-35°C\n• Meilleure période : avril-mai et septembre-octobre";
        } else {
            return "🌤️ Weather in Tunisia:\n• North: Mild, 15-25°C\n• South: Hot & dry, 25-35°C\n• Best time: April-May & September-October";
        }
    }

    private static String getEquipmentInfo(String lang) {
        if (lang.equals("AR")) {
            return "🎒 ما تحتاج لجلبه معك :\n✓ خيمة أو كيس نوم\n✓ مصباح يدوي\n✓ ملابس دافئة\n✓ واقي الشمس\n✓ أدوات الطهي\n\nنحن نوفر : مرافق صحية، ماء، كهرباء، مقاعد";
        } else if (lang.equals("FR")) {
            return "🎒 Ce qu'il faut apporter :\n✓ Tente ou sac de couchage\n✓ Lampe de poche\n✓ Vêtements chauds\n✓ Crème solaire\n✓ Ustensiles de cuisine\n\nNous fournissons : sanitaires, eau, électricité, tables";
        } else {
            return "🎒 What to Bring:\n✓ Tent or sleeping bag\n✓ Flashlight\n✓ Warm clothing\n✓ Sunscreen\n✓ Cooking utensils\n\nWe Provide: Facilities, water, electricity, tables";
        }
    }

    private static String getThanks(String lang) {
        if (lang.equals("AR")) {
            return "😊 على الرحب والسعة ! لا تتردد في السؤال عن أي شيء آخر !";
        } else if (lang.equals("FR")) {
            return "😊 Avec plaisir ! N'hésitez pas si vous avez d'autres questions !";
        } else {
            return "😊 You're welcome! Feel free to ask anything else!";
        }
    }

    private static String getGoodbye(String lang) {
        if (lang.equals("AR")) {
            return "👋 وداعاً ! استمتع بإقامتك في EcoCamp !";
        } else if (lang.equals("FR")) {
            return "👋 Au revoir ! Profitez de votre séjour à EcoCamp !";
        } else {
            return "👋 Goodbye! Enjoy your stay at EcoCamp!";
        }
    }

    private static String getActivitiesInfo(String lang) {
        if (lang.equals("AR")) {
            return "🎯 الأنشطة المتاحة :\n🚴 الدراجات والمشي\n🏊 السباحة والرياضات المائية\n🎣 الصيد\n🔥 حفلات النار\n🍽️ وجبات جماعية\n🎪 فعاليات ترفيهية";
        } else if (lang.equals("FR")) {
            return "🎯 Activités disponibles :\n🚴 VTT et randonnée\n🏊 Baignade et sports nautiques\n🎣 Pêche\n🔥 Feux de camp\n🍽️ Repas en groupe\n🎪 Événements et divertissements";
        } else {
            return "🎯 Available Activities:\n🚴 Biking & hiking\n🏊 Swimming & water sports\n🎣 Fishing\n🔥 Campfires\n🍽️ Group meals\n🎪 Entertainment events";
        }
    }

    private static String getFamilyInfo(String lang) {
        if (lang.equals("AR")) {
            return "👨‍👩‍👧‍👦 حجوزاتنا صديقة للعائلات !\n✓ أنشطة للأطفال\n✓ مناطق آمنة وموثوقة\n✓ وجبات مناسبة للأطفال\n✓ مراقبة آمنة\nتواصل معنا للحصول على أسعار خاصة للعائلات !";
        } else if (lang.equals("FR")) {
            return "👨‍👩‍👧‍👦 Nos campings sont famille-friendly !\n✓ Activités pour enfants\n✓ Zones sécurisées\n✓ Repas adaptés aux enfants\n✓ Supervision sécurisée\nContactez-nous pour des tarifs famille spéciaux !";
        } else {
            return "👨‍👩‍👧‍👦 Family-Friendly Campings!\n✓ Kids activities\n✓ Safe zones\n✓ Kid-friendly meals\n✓ Secure supervision\nContact us for special family rates!";
        }
    }

    private static String getDefaultMessage(String lang) {
        if (lang.equals("AR")) {
            return "اكتب سؤالاً ! يمكنك أن تسأل عن :\n• الحجوزات (حجز 1, حجز 2)\n• الأسعار\n• الآراء والتقييمات\n• الحجوزات المتاحة\n• الأنشطة\n• المعدات\n• التواصل";
        } else if (lang.equals("FR")) {
            return "Écrivez un message ! Vous pouvez demander :\n• Réservations (camping 1, camping 2)\n• Prix\n• Avis et évaluations\n• Disponibilité\n• Activités\n• Équipement\n• Contact";
        } else {
            return "Type a message! You can ask about:\n• Reservations (camping 1, camping 2)\n• Prices\n• Reviews & ratings\n• Availability\n• Activities\n• Equipment\n• Contact";
        }
    }

    private static String getUnknownMessage(String lang, String message) {
        if (lang.equals("AR")) {
            return "❓ لم أفهم « " + message + " ».\n\nحاول أن تسأل عن:\n• الحجوزات\n• الأسعار\n• الآراء\n• الأنشطة\n• معلومات التواصل";
        } else if (lang.equals("FR")) {
            return "❓ Je ne comprends pas « " + message + " ».\n\nTry asking about:\n• Réservations\n• Prix\n• Avis\n• Activités\n• Infos de contact";
        } else {
            return "❓ I don't understand \"" + message + "\".\n\nTry asking about:\n• Reservations\n• Prices\n• Reviews\n• Activities\n• Contact info";
        }
    }

    /**
     * Extract camping number from message (e.g., "camping 1", "حجز 2", etc.)
     */
    private static int extractCampingNumber(String message) {
        String lower = message.toLowerCase().trim();
        
        // Look for patterns like "camping 1", "حجز 1", "1", etc.
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\\b([0-9])\\b");
        java.util.regex.Matcher matcher = pattern.matcher(lower);
        
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException e) {
                return -1;
            }
        }
        return -1;
    }

    /**
     * Get camping details by number (1, 2, 3, etc.) - multilingual
     */
    private static String getCampingDetailsByNumber(int number, String lang) {
        try {
            List<CampingSite> campings = dbHelper.getAllCampingSites();
            
            if (number < 1 || number > campings.size()) {
                if (lang.equals("AR")) {
                    return "❌ الرقم غير صحيح. الرجاء اختيار رقم بين 1 و " + campings.size();
                } else if (lang.equals("FR")) {
                    return "❌ Numéro invalide. Veuillez choisir entre 1 et " + campings.size();
                } else {
                    return "❌ Invalid number. Please choose between 1 and " + campings.size();
                }
            }

            CampingSite camp = campings.get(number - 1);
            StringBuilder result = new StringBuilder();
            
            if (lang.equals("AR")) {
                result.append("🏕️ تفاصيل الحجز #").append(number).append(" :\n\n");
                result.append("📍 الاسم : ").append(camp.getName()).append("\n");
                result.append("💰 السعر : ").append(camp.getPrice()).append(" DT/نقطة\n");
            } else if (lang.equals("FR")) {
                result.append("🏕️ Détails du camping #").append(number).append(" :\n\n");
                result.append("📍 Nom : ").append(camp.getName()).append("\n");
                result.append("💰 Prix : ").append(camp.getPrice()).append(" DT/nuit\n");
            } else {
                result.append("🏕️ Camping #").append(number).append(" Details:\n\n");
                result.append("📍 Name: ").append(camp.getName()).append("\n");
                result.append("💰 Price: ").append(camp.getPrice()).append(" DT/night\n");
            }
            
            // Get reviews for this camping
            Cursor cursor = dbHelper.getComments();
            StringBuilder reviews = new StringBuilder();
            if (cursor != null && cursor.getCount() > 0) {
                int reviewCount = 0;
                while (cursor.moveToNext() && reviewCount < 3) {
                    try {
                        String comment = cursor.getString(cursor.getColumnIndexOrThrow("comment"));
                        int rating = cursor.getInt(cursor.getColumnIndexOrThrow("rating"));
                        
                        StringBuilder stars = new StringBuilder();
                        for (int i = 0; i < 5; i++) {
                            stars.append(i < rating ? "★" : "☆");
                        }
                        
                        reviews.append("\n⭐ ").append(stars).append(" : ").append(comment);
                        reviewCount++;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                if (cursor != null) {
                    cursor.close();
                }
            }
            
            if (reviews.length() > 0) {
                if (lang.equals("AR")) {
                    result.append("\n📝 الآراء :").append(reviews);
                } else if (lang.equals("FR")) {
                    result.append("\n📝 Avis :").append(reviews);
                } else {
                    result.append("\n📝 Reviews:").append(reviews);
                }
            } else {
                if (lang.equals("AR")) {
                    result.append("\n📝 لا توجد آراء حتى الآن");
                } else if (lang.equals("FR")) {
                    result.append("\n📝 Aucun avis pour le moment");
                } else {
                    result.append("\n📝 No reviews yet");
                }
            }
            
            if (lang.equals("AR")) {
                result.append("\n\n💡 للحجز، اذهب إلى تاب 'الحجوزات'");
            } else if (lang.equals("FR")) {
                result.append("\n\n💡 Pour réserver, allez à l'onglet 'Réservation'");
            } else {
                result.append("\n\n💡 To book, go to 'Reservations' tab");
            }
            return result.toString();
        } catch (Exception e) {
            if (lang.equals("AR")) {
                return "❌ خطأ في جلب التفاصيل.";
            } else if (lang.equals("FR")) {
                return "❌ Erreur lors de la récupération des détails.";
            } else {
                return "❌ Error retrieving details.";
            }
        }
    }

    /**
     * Get list of campings with numbers - multilingual
     */
    private static String getCampingsInfo(String lang) {
        try {
            StringBuilder result = new StringBuilder();
            
            if (lang.equals("AR")) {
                result.append("🏕️ الحجوزات المتاحة :\n");
            } else if (lang.equals("FR")) {
                result.append("🏕️ Campings disponibles :\n");
            } else {
                result.append("🏕️ Available Campings:\n");
            }
            
            List<CampingSite> campings = dbHelper.getAllCampingSites();
            
            if (campings.isEmpty()) {
                if (lang.equals("AR")) {
                    return "لا توجد حجوزات متاحة حالياً.";
                } else if (lang.equals("FR")) {
                    return "Aucun camping disponible actuellement.";
                } else {
                    return "No campings available at the moment.";
                }
            }

            int index = 1;
            for (CampingSite camp : campings) {
                result.append(index).append(". ").append(camp.getName())
                      .append(" - ").append(camp.getPrice());
                if (lang.equals("AR")) {
                    result.append(" DT/نقطة\n");
                } else {
                    result.append(" DT/night\n");
                }
                index++;
            }
            
            if (lang.equals("AR")) {
                result.append("\n💡 اكتب: 'حجز 1' أو 'camping 2' للتفاصيل");
            } else if (lang.equals("FR")) {
                result.append("\n💡 Tapez: 'camping 1' ou 'réservation 2' pour détails");
            } else {
                result.append("\n💡 Type: 'camping 1' or 'booking 2' for details");
            }
            return result.toString();
        } catch (Exception e) {
            if (lang.equals("AR")) {
                return "❌ خطأ في جلب الحجوزات.";
            } else if (lang.equals("FR")) {
                return "❌ Erreur lors de la récupération des campings.";
            } else {
                return "❌ Error retrieving campings.";
            }
        }
    }

    /**
     * Get camping prices - multilingual
     */
    private static String getCampingPrices(String lang) {
        try {
            StringBuilder result = new StringBuilder();
            List<CampingSite> campings = dbHelper.getAllCampingSites();
            
            if (campings.isEmpty()) {
                if (lang.equals("AR")) {
                    return "لا توجد حجوزات متاحة.";
                } else if (lang.equals("FR")) {
                    return "Aucun camping disponible.";
                } else {
                    return "No campings available.";
                }
            }

            for (CampingSite camp : campings) {
                result.append("• ").append(camp.getName()).append(" : ")
                      .append(camp.getPrice()).append(" DT/nuit\n");
            }
            return result.toString();
        } catch (Exception e) {
            if (lang.equals("AR")) {
                return "❌ خطأ في جلب الأسعار.";
            } else if (lang.equals("FR")) {
                return "❌ Erreur lors de la récupération des prix.";
            } else {
                return "❌ Error retrieving prices.";
            }
        }
    }

    /**
     * Get availability status - multilingual
     */
    private static String getAvailabilityStatus(String lang) {
        try {
            StringBuilder result = new StringBuilder();
            List<CampingSite> campings = dbHelper.getAllCampingSites();
            List<Reservation> reservations = dbHelper.getAllReservations();

            if (campings.isEmpty()) {
                if (lang.equals("AR")) {
                    return "لا توجد حجوزات متاحة.";
                } else if (lang.equals("FR")) {
                    return "Aucun camping disponible.";
                } else {
                    return "No campings available.";
                }
            }

            for (CampingSite camp : campings) {
                // Count reservations for this camping
                long reservationCount = reservations.stream()
                        .filter(r -> r.getCampName().equalsIgnoreCase(camp.getName()))
                        .count();

                String status;
                if (lang.equals("AR")) {
                    status = reservationCount > 2 ? "⚠️ مطلوب جداً" : "✅ متاح";
                } else if (lang.equals("FR")) {
                    status = reservationCount > 2 ? "⚠️ Très demandé" : "✅ Disponible";
                } else {
                    status = reservationCount > 2 ? "⚠️ Highly booked" : "✅ Available";
                }
                result.append("• ").append(camp.getName()).append(" : ").append(status).append("\n");
            }

            return result.toString();
        } catch (Exception e) {
            if (lang.equals("AR")) {
                return "❌ خطأ في فحص التوفر.";
            } else if (lang.equals("FR")) {
                return "❌ Erreur lors de la vérification de la disponibilité.";
            } else {
                return "❌ Error checking availability.";
            }
        }
    }

    /**
     * Get reviews and ratings - multilingual
     */
    private static String getReviewsAndRatings(String lang) {
        try {
            StringBuilder result = new StringBuilder();
            
            if (lang.equals("AR")) {
                result.append("⭐ آراء العملاء :\n\n");
            } else if (lang.equals("FR")) {
                result.append("⭐ Avis des clients :\n\n");
            } else {
                result.append("⭐ Customer Reviews:\n\n");
            }
            
            Cursor cursor = dbHelper.getComments();

            if (cursor == null || cursor.getCount() == 0) {
                if (lang.equals("AR")) {
                    return "لا توجد آراء حتى الآن.";
                } else if (lang.equals("FR")) {
                    return "Aucun avis pour le moment.";
                } else {
                    return "No reviews yet.";
                }
            }

            int count = 0;
            while (cursor.moveToNext() && count < 5) {
                try {
                    String email = cursor.getString(cursor.getColumnIndexOrThrow("userEmail"));
                    String comment = cursor.getString(cursor.getColumnIndexOrThrow("comment"));
                    int rating = cursor.getInt(cursor.getColumnIndexOrThrow("rating"));

                    // Build stars display
                    StringBuilder stars = new StringBuilder();
                    for (int i = 0; i < 5; i++) {
                        stars.append(i < rating ? "★" : "☆");
                    }

                    result.append(stars).append(" (").append(rating).append("/5)\n")
                          .append("💬 ").append(comment).append("\n")
                          .append("— ").append(email).append("\n\n");

                    count++;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            if (cursor != null) {
                cursor.close();
            }

            if (result.length() <= 50) { // Only header
                if (lang.equals("AR")) {
                    return "لا توجد آراء متاحة.";
                } else if (lang.equals("FR")) {
                    return "Aucun avis disponible.";
                } else {
                    return "No reviews available.";
                }
            }
            return result.toString();
        } catch (Exception e) {
            if (lang.equals("AR")) {
                return "❌ خطأ في جلب الآراء.";
            } else if (lang.equals("FR")) {
                return "❌ Erreur lors de la récupération des avis.";
            } else {
                return "❌ Error retrieving reviews.";
            }
        }
    }

    /**
     * Get campings info with quick reply options (numbered buttons)
     */
    private static String getCampingsInfoWithQuickReplies(String lang, List<String> quickReplies, List<String> quickReplyValues) {
        try {
            StringBuilder result = new StringBuilder();
            
            if (lang.equals("AR")) {
                result.append("🏕️ اختر حجزاً برقمه :\n\n");
            } else if (lang.equals("FR")) {
                result.append("🏕️ Choisissez un camping par son numéro :\n\n");
            } else {
                result.append("🏕️ Choose a camping by its number:\n\n");
            }
            
            List<CampingSite> campings = dbHelper.getAllCampingSites();
            
            if (campings.isEmpty()) {
                if (lang.equals("AR")) {
                    return "لا توجد حجوزات متاحة حالياً.";
                } else if (lang.equals("FR")) {
                    return "Aucun camping disponible actuellement.";
                } else {
                    return "No campings available at the moment.";
                }
            }

            // Build camping list with prices
            int index = 1;
            for (CampingSite camp : campings) {
                result.append(index).append(". ").append(camp.getName())
                      .append(" - ").append(camp.getPrice());
                if (lang.equals("AR")) {
                    result.append(" DT/نقطة\n");
                } else {
                    result.append(" DT/night\n");
                }
                
                // Add quick reply button (number)
                quickReplies.add(String.valueOf(index));
                quickReplyValues.add(String.valueOf(index)); // The value sent when clicked
                
                index++;
            }
            
            return result.toString();
        } catch (Exception e) {
            if (lang.equals("AR")) {
                return "❌ خطأ في جلب الحجوزات.";
            } else if (lang.equals("FR")) {
                return "❌ Erreur lors de la récupération des campings.";
            } else {
                return "❌ Error retrieving campings.";
            }
        }
    }
}

