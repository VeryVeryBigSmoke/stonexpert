# Walkthrough - Manage Users Feature

Implemented the `ManageUsersFragment` and associated components allowing admins to view all users, update their account information, toggle account deactivation/reactivation, and delete accounts permanently.

## Changes Made

### Navigation & Graph
- **[shopping_graph.xml](file:///C:/Users/veryv/AndroidStudioProjects/StoneXpert/app/src/main/res/navigation/shopping_graph.xml)**: Added `manageUsersFragment` destination and action from `profileFragment`.

### Layouts & Adapters
- **[fragment_manage_users.xml](file:///C:/Users/veryv/AndroidStudioProjects/StoneXpert/app/src/main/res/layout/fragment_manage_users.xml)**: Main list screen layout for managing users.
- **[manage_users_rv_item.xml](file:///C:/Users/veryv/AndroidStudioProjects/StoneXpert/app/src/main/res/layout/manage_users_rv_item.xml)**: Card item layout for user rows.
- **[dialog_admin_edit_user.xml](file:///C:/Users/veryv/AndroidStudioProjects/StoneXpert/app/src/main/res/layout/dialog_admin_edit_user.xml)**: Admin dialog for editing user details, changing role, toggling deactivation, and deleting users.
- **[ManageUsersAdapter.kt](file:///C:/Users/veryv/AndroidStudioProjects/StoneXpert/app/src/main/java/com/example/stonexpert/adapters/ManageUsersAdapter.kt)**: RecyclerView adapter for listing users.

### ViewModels & Fragments
- **[ManageUsersViewModel.kt](file:///C:/Users/veryv/AndroidStudioProjects/StoneXpert/app/src/main/java/com/example/stonexpert/viewmodel/ManageUsersViewModel.kt)**: Real-time Firestore snapshot listener fetching all users and providing update/delete methods.
- **[ManageUsersFragment.kt](file:///C:/Users/veryv/AndroidStudioProjects/StoneXpert/app/src/main/java/com/example/stonexpert/fragments/settings/ManageUsersFragment.kt)**: Fragment wiring up user list and admin edit/delete dialogs.

### Profile Integration
- **[ProfileFragment.kt](file:///C:/Users/veryv/AndroidStudioProjects/StoneXpert/app/src/main/java/com/example/stonexpert/fragments/shopping/ProfileFragment.kt)**: Wired the `"Kullanıcıları Yönet"` option to navigate to `ManageUsersFragment`.

## Verification Results

### Automated Tests
- Gradle build (`app:assembleDebug`) completed successfully with zero errors.
