package com.artemonre.onemoretodolist.feature.todolist.domain

// Date is oldest first - it keeps its original name (stored in preferences, and the default)
// from before newest first existed.
enum class TodoSortOption { Date, DateNewestFirst, Manual, Text }
