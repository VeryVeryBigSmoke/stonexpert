# ManageUsers Fragment Implementation Plan

Provide a comprehensive admin management interface for all users: viewing all users, updating their account information, deactivating/reactivating accounts, and deleting accounts permanently.

## User Review Required

> [!IMPORTANT]
> - Deleting users permanently will delete their user document from Firestore.
> - Admins will be able to edit any user's profile details (First Name, Last Name, Email, Role) and toggle their active/deactivated status.

## Proposed Changes

### Navigation & Graph
#### [MODIFY] [shopping_graph.xml](file:///C:/Users/veryv/AndroidStudioProjects/StoneXpert/app/src/main/res/navigation/shopping_graph.xml)
- Add `manageUsersFragment` destination and action from `profileFragment`.

### Layouts & Adapters
#### [NEW] [fragment_manage_users.xml](file:///C:/Users/veryv/AndroidStudioProjects/StoneXpert/app/src/main/res/layout/fragment_manage_users.xml)
- Toolbar with close button, RecyclerView for user list, ProgressBar, and empty view.
#### [NEW] [manage_users_rv_item.xml](file:///C:/Users/veryv/AndroidStudioProjects/StoneXpert/app/src/main/res/layout/manage_users_rv_item.xml)
- Card item showing user avatar/name, email, role badge, and status.
#### [NEW] [dialog_admin_edit_user.xml](file:///C:/Users/veryv/AndroidStudioProjects/StoneXpert/app/src/main/res/layout/dialog_admin_edit_user.xml)
- Dialog/bottom sheet to edit user info, toggle deactivation, and delete user.
#### [NEW] [ManageUsersAdapter.kt](file:///C:/Users/veryv/AndroidStudioProjects/StoneXpert/app/src/main/java/com/example/stonexpert/adapters/ManageUsersAdapter.kt)
- RecyclerView adapter using ListAdapter and DiffUtil.

### ViewModels & Fragments
#### [NEW] [ManageUsersViewModel.kt](file:///C:/Users/veryv/AndroidStudioProjects/StoneXpert/app/src/main/java/com/example/stonexpert/viewmodel/ManageUsersViewModel.kt)
- Real-time listener fetching all users from Firestore collection `"user"`.
- Methods: `updateUser`, `toggleDeactivation`, `deleteUser`.
#### [NEW] [ManageUsersFragment.kt](file:///C:/Users/veryv/AndroidStudioProjects/StoneXpert/app/src/main/java/com/example/stonexpert/fragments/settings/ManageUsersFragment.kt)
- Fragment implementation observing users and handling admin actions.

### Profile Integration
#### [MODIFY] [ProfileFragment.kt](file:///C:/Users/veryv/AndroidStudioProjects/StoneXpert/app/src/main/java/com/example/stonexpert/fragments/shopping/ProfileFragment.kt)
- Navigate to `ManageUsersFragment` when clicking `linearManageUsers`.

## Verification Plan

### Automated Tests
- Build project using Gradle (`app:assembleDebug`).

### Manual Verification
- Log in as an admin account, open Profile -> Admin Panel -> "Kullanıcıları Yönet", test viewing users, editing info, deactivating/reactivating, and deleting.
