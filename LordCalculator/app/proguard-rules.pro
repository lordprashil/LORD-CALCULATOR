# Room and DataStore ship their own consumer rules.
# Keep the calculation engine enum names for DataStore persistence.
-keepclassmembers enum calculator.** { *; }
