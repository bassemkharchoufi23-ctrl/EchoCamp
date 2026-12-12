# Task: Unify Footer and Bottom Navigation in User Pages

## Steps to complete:

- [ ] Update footer and bottom navigation layouts in all user-related XML layout files to match the provided design.
  - Target layout files (app/src/main/res/layout/):
    - activity_profile.xml
    - activity_booking.xml
    - activity_assistant.xml
    - activity_map.xml
    - activity_reservation_form.xml
    - activity_view_campings.xml
    - activity_register.xml (if exists and relevant)
  - Replace footer and bottom_nav sections with the consistent user design.

- [ ] Ensure all user activity Java files initialize bottom navigation with NavigationHelper.setupNavigation(this, activeIconId).
  - User Java files to verify:
    - ProfileActivity.java
    - BookingActivity.java
    - AssistantActivity.java
    - MapActivity.java
    - ReservationFormActivity.java
    - ViewCampingsActivity.java
    - RegisterActivity.java (if applicable)

- [ ] Leave admin pages and admin layout files unchanged.

- [ ] Verify NavigationHelper.java is correctly controlling icon colors and navigation link behavior.

- [ ] Test changes after implementation to confirm footer linking and icon color correctness.

## Next Steps:

- Implement layout updates for user pages.
- Confirm and add NavigationHelper calls to user activities.
- Final testing.
