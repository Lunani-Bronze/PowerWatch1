package com.bronze.powerwatch.navigation

// ── Route constants ───────────────────────────────────────────────────────────
const val ROUTE_SPLASH      = "splash"
const val ROUTE_LOGIN       = "login"
const val ROUTE_REGISTER    = "register"
const val ROUTE_DASHBOARD   = "dashboard"
const val ROUTE_ADD_METER   = "add_meter"
const val ROUTE_EDIT_METER  = "edit_meter/{meterNumber}"
const val ROUTE_PAY_TOKEN   = "pay_token"
const val ROUTE_HISTORY     = "history/{meterNumber}"
const val ROUTE_PROFILE     = "profile"

// ── Route builders ────────────────────────────────────────────────────────────
fun editMeterRoute(meterNumber: String) = "edit_meter/$meterNumber"
fun historyRoute(meterNumber: String)   = "history/$meterNumber"