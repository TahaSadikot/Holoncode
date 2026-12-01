/**
 * Structure of the /mad page: practicals -> sections -> files.
 * File paths are relative to src/mad/code/ and a file may appear in several practicals.
 */

export interface MadSection {
  title: string;
  files: string[];
}

export interface MadGroup {
  id: string;
  title: string;
  week: string;
  description: string;
  sections: MadSection[];
}

const P2 = "P2/app/src/main/java/com/example/p2/";
const RT = "Restaurant_Table_Management/app/src/main/java/com/example/restaurant_table_management/";

export const MAD_GROUPS: MadGroup[] = [
  {
    id: "setup",
    title: "Setup and Dashboard",
    week: "Weeks 1 and 2",
    description:
      "Project configuration (Gradle, version catalog, manifest), MainActivity, the practicals menu and the personalised greeting screen.",
    sections: [
      {
        title: "Gradle and manifest",
        files: [
          "P2/settings.gradle.kts",
          "P2/build.gradle.kts",
          "P2/app/build.gradle.kts",
          "P2/gradle/libs.versions.toml",
          "P2/app/src/main/AndroidManifest.xml",
        ],
      },
      {
        title: "Entry point and screens",
        files: [`${P2}MainActivity.kt`, `${P2}screens/Menu.kt`, `${P2}screens/P1.kt`],
      },
      {
        title: "Theme",
        files: [`${P2}ui/theme/Color.kt`, `${P2}ui/theme/Theme.kt`, `${P2}ui/theme/Type.kt`],
      },
    ],
  },
  {
    id: "form",
    title: "Restaurant Data Entry Form",
    week: "Week 3",
    description:
      "Column, Row, OutlinedTextField, RadioButton, FilterChip, state management, input validation and a list of registered restaurants.",
    sections: [{ title: "Screen", files: [`${P2}screens/P2.kt`] }],
  },
  {
    id: "navigation",
    title: "Navigation and Data Passing",
    week: "Week 4",
    description:
      "Type-safe routes with Kotlin Serialization, NavHost, argument passing with toRoute() and back stack control with popUpTo.",
    sections: [
      {
        title: "Routes and NavHost",
        files: [`${P2}MainActivity.kt`, `${P2}navigation/NavActions.kt`, `${P2}models/UserProfile.kt`],
      },
      { title: "Screens", files: [`${P2}screens/P3.kt`, `${P2}screens/P3_Display.kt`] },
    ],
  },
  {
    id: "room",
    title: "Room Database and Passbook",
    week: "Week 5",
    description:
      "SQLite Room: Entity, DAO, Database, ViewModel with StateFlow, Snackbar undo, and the Paytm Passbook app with SUM queries and category filters.",
    sections: [
      {
        title: "Users: Room layer",
        files: [`${P2}room/User.kt`, `${P2}room/UserDao.kt`, `${P2}room/AppDatabase.kt`, `${P2}room/UserViewModel.kt`],
      },
      { title: "Users: screen", files: [`${P2}screens/P4.kt`] },
      {
        title: "Passbook: Room layer",
        files: [
          `${P2}passbook/TransactionEntity.kt`,
          `${P2}passbook/TransactionDao.kt`,
          `${P2}passbook/PassbookDatabase.kt`,
          `${P2}passbook/TransactionViewModel.kt`,
        ],
      },
      { title: "Passbook: screen", files: [`${P2}screens/PassbookScreen.kt`] },
    ],
  },
  {
    id: "restaurant",
    title: "Restaurant Table Management",
    week: "Week 6",
    description:
      "Complete app: floor plan, menu and orders with a relational Room database, MVVM, Repository, type-safe navigation and bottom navigation.",
    sections: [
      {
        title: "Gradle and manifest",
        files: [
          "Restaurant_Table_Management/settings.gradle.kts",
          "Restaurant_Table_Management/build.gradle.kts",
          "Restaurant_Table_Management/app/build.gradle.kts",
          "Restaurant_Table_Management/gradle/libs.versions.toml",
          "Restaurant_Table_Management/app/src/main/AndroidManifest.xml",
        ],
      },
      { title: "Entry point", files: [`${RT}MainActivity.kt`, `${RT}ui/RestaurantApp.kt`] },
      {
        title: "Database: entities",
        files: [
          `${RT}data/local/entity/RestaurantTableEntity.kt`,
          `${RT}data/local/entity/MenuItemEntity.kt`,
          `${RT}data/local/entity/OrderEntity.kt`,
          `${RT}data/local/entity/OrderItemEntity.kt`,
        ],
      },
      {
        title: "Database: DAOs, database and seed",
        files: [
          `${RT}data/local/dao/TableDao.kt`,
          `${RT}data/local/dao/MenuItemDao.kt`,
          `${RT}data/local/dao/OrderDao.kt`,
          `${RT}data/local/RestaurantDatabase.kt`,
          `${RT}data/local/SeedCallback.kt`,
        ],
      },
      {
        title: "Repository and models",
        files: [
          `${RT}data/RestaurantRepository.kt`,
          `${RT}data/Mappers.kt`,
          `${RT}data/SampleData.kt`,
          `${RT}model/Models.kt`,
        ],
      },
      {
        title: "ViewModels and UI state",
        files: [
          `${RT}viewmodel/TablesViewModel.kt`,
          `${RT}viewmodel/MenuViewModel.kt`,
          `${RT}viewmodel/OrderViewModel.kt`,
          `${RT}ui/state/UiStates.kt`,
        ],
      },
      {
        title: "Navigation",
        files: [`${RT}navigation/Routes.kt`, `${RT}navigation/AppNavHost.kt`, `${RT}navigation/AppBottomBar.kt`],
      },
      {
        title: "Screens",
        files: [`${RT}ui/screens/TablesScreen.kt`, `${RT}ui/screens/MenuScreen.kt`, `${RT}ui/screens/OrderScreen.kt`],
      },
      {
        title: "Components",
        files: [
          `${RT}ui/components/CommonComponents.kt`,
          `${RT}ui/components/TableCard.kt`,
          `${RT}ui/components/TableSummaryRow.kt`,
          `${RT}ui/components/MenuItemCard.kt`,
          `${RT}ui/components/OrderLineCard.kt`,
          `${RT}ui/components/QuantityStepper.kt`,
          `${RT}ui/components/BillBar.kt`,
        ],
      },
      {
        title: "Dialogs and sheets",
        files: [
          `${RT}ui/dialogs/AddTableDialog.kt`,
          `${RT}ui/dialogs/AddMenuItemSheet.kt`,
          `${RT}ui/dialogs/MenuPickerSheet.kt`,
        ],
      },
      {
        title: "Theme and utilities",
        files: [
          `${RT}ui/theme/Color.kt`,
          `${RT}ui/theme/StatusColors.kt`,
          `${RT}ui/theme/Theme.kt`,
          `${RT}ui/theme/Type.kt`,
          `${RT}ui/util/Formatters.kt`,
          `${RT}ui/util/Padding.kt`,
        ],
      },
    ],
  },
];

// Raw text of every copied source file, keyed by path relative to src/mad/code/.
const rawFiles = import.meta.glob("./code/**/*", {
  query: "?raw",
  import: "default",
  eager: true,
}) as Record<string, string>;

export const SOURCES: Record<string, string> = Object.fromEntries(
  Object.entries(rawFiles).map(([key, value]) => [key.replace("./code/", ""), value]),
);

export function fileName(path: string): string {
  return path.slice(path.lastIndexOf("/") + 1);
}

export function groupFiles(group: MadGroup): string[] {
  return group.sections.flatMap((s) => s.files);
}

export function languageOf(path: string): "kotlin" | "xml" | "toml" {
  if (path.endsWith(".xml")) return "xml";
  if (path.endsWith(".toml")) return "toml";
  return "kotlin"; // .kt and .kts
}
