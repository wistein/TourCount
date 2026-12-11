package com.wmstein.tourcount.widgets

/***************************************************************************************************
 * Copyright © 2016-2026, Wilhelm Stein, Bonn, Germany
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use any of its files except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 ***************************************************************************************************
 *
 * EditIndividualWidget.kt is used by EditIndividualActivity.kt
 *
 * Created by wmstein for com.wmstein.tourcount on 2016-05-15.
 * Last edited in Java on 2022-03-26,
 * converted to Kotlin on 2023-07-09,
 * last edited on 2026-11-21
 **************************************************************************************************/

import android.content.Context
import android.text.Editable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

import com.wmstein.tourcount.AutoFitEditText
import com.wmstein.tourcount.R
import com.wmstein.tourcount.TourCountApplication

import java.util.Objects

class EditIndividualWidget(context: Context, attrs: AttributeSet?) : LinearLayout(context, attrs) {
    // Locality
    private val widgetLoc1: TextView
    private val widgetLoc2: EditText

    // Stadium
    private val widgetStad1: TextView
    private val widgetStad2: TextView

    // State_1-6
    private val widgetStat1: TextView
    private val widgetStat2: EditText

    // Number of individuals
    private val widgetCnt1: TextView
    private val widgetCnt2: AutoFitEditText

    // x-coord
    private val widgetXCrd1: TextView
    private val widgetXCrd2: TextView

    // y-coord
    private val widgetYCrd1: TextView
    private val widgetYCrd2: TextView

    // Height (z-coord)
    private val widgetZCrd1: TextView
    private val widgetZCrd2: EditText

    // Notes
    private val widgetIndNote1: TextView
    private val widgetIndNote2: AutoCompleteTextView

    // Preferences
    private val prefs = TourCountApplication.getPrefs()
    private var gpsPref = false // Use GPS and Reverse Geocoding

    private val suggestions = ArrayList(listOf(*resources.getStringArray(R.array.indiv_notes_options)))
    private val indivNotesAdapter = ArrayAdapter(context, android.R.layout.select_dialog_item,
        suggestions)
    private var selectedValue = ""

    val inflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater

    init {
        gpsPref = prefs.getBoolean("pref_gps", false) // Use GPS and Reverse Geocoding

        Objects.requireNonNull(inflater)
            .inflate(R.layout.widget_edit_individual, this, true)

        widgetLoc1 = findViewById(R.id.widget_Locality1) // Locality
        widgetLoc2 = findViewById(R.id.widget_Locality2)
        widgetZCrd1 = findViewById(R.id.widget_ZCoord1) // Height
        widgetZCrd2 = findViewById(R.id.widget_ZCoord2)

        widgetXCrd1 = findViewById(R.id.widget_XCoord1) // Latitude
        widgetXCrd2 = findViewById(R.id.widget_XCoord2)
        widgetYCrd1 = findViewById(R.id.widget_YCoord1) // Longitude
        widgetYCrd2 = findViewById(R.id.widget_YCoord2)

        widgetStad1 = findViewById(R.id.widget_Stadium1) // Phase
        widgetStad2 = findViewById(R.id.widget_Stadium2)
        widgetStat1 = findViewById(R.id.widget_State1) // State_1-6
        widgetStat2 = findViewById(R.id.widget_State2)
        widgetCnt1 = findViewById(R.id.widget_Count1) // Number of individuals
        widgetCnt2 = findViewById(R.id.widget_Count2)

        widgetIndNote1 = findViewById(R.id.widget_IndivNote1) // Notes head
        widgetIndNote2 = findViewById(R.id.widget_IndivNote2) // Notes text

        widgetIndNote2.setAdapter(indivNotesAdapter) // Property access syntax: Error
        widgetIndNote2.setOnFocusChangeListener {
                _, hasFocus ->
            if (hasFocus)
                widgetIndNote2.showDropDown()
        }
        widgetIndNote2.setOnItemClickListener {
                parent, _, position, _ ->
            selectedValue = parent.getItemAtPosition(position).toString()
        }
        setIndivNotes(selectedValue)
    }

    // Following the GETS and SETS
    // Locality
    fun setWidgetLocality1(title: String) {
        widgetLoc1.text = title
    }

    var widgetLocality2: String
        get() = widgetLoc2.text.toString()
        set(name) {
            widgetLoc2.setText(name)
        }

    // Latitude
    fun setWidgetXCoord1(title: String) {
        widgetXCrd1.text = title
    }

    fun setWidgetXCoord2(name: String) {
        widgetXCrd2.text = name
    }

    // Longitude
    fun setWidgetYCoord1(title: String) {
        widgetYCrd1.text = title
    }

    fun setWidgetYCoord2(name: String) {
        widgetYCrd2.text = name
    }

    // GPS height
    fun setWidgetZCoord1(title: String) {
        widgetZCrd1.text = title
    }

    fun getWidgetZCoord2(): String {
        return widgetZCrd2.text.toString()
    }

    fun setWidgetZCoord2(title: String) {
        widgetZCrd2.setText(title)
    }

    // Phase
    fun setWidgetStadium1(title: String) {
        widgetStad1.text = title
    }

    // Status
    fun setWidgetState1(title: String) {
        widgetStat1.text = title
    }

    // Number of individuals
    fun setWidgetCount1(title: String) {
        widgetCnt1.text = title
    }

    // Notes
    fun setWidgetIndivNote1(title: String) {
        widgetIndNote1.text = title
    }

    // Get stadium with plausi
    var widgetStadium2: String
        get() = widgetStad2.text.toString()
        set(name) {
            widgetStad2.text = name
        }

    fun widgetState1(enabled: Boolean) {
        if (enabled) widgetStat1.visibility = VISIBLE else widgetStat1.visibility = INVISIBLE
    }

    // Get state number with plausi
    val widgetState2: String
        get() {
            var text = widgetStat2.text.toString()
            if (text == "-") text = "0"
            val regEx = Regex("^[0-9]*$")
            return if (text == "") "0" else if (!text.trim { it <= ' ' }
                    .matches(regEx)) "100" else {
                try {
                    text.replace("\\D".toRegex(), "")
                } catch (_: NumberFormatException) {
                    "0"
                }
            }
        }

    // Set state visibility only for imagos
    fun widgetState2(enabled: Boolean) {
        if (enabled) widgetStat2.visibility = VISIBLE else widgetStat2.visibility = INVISIBLE
    }

    fun setWidgetState2(name: String) {
        widgetStat2.setText(name)
    }

    // Get number of individuals
    var widgetCount2: Int
        get() {
            val text = widgetCnt2.text.toString()
            return try {
                // value >= 0
                text.replace("\\D".toRegex(), "").toInt()
            } catch (_: NumberFormatException) {
                -1 // count < 0 or text has no digit
            }
        }
        set(name) {
            widgetCnt2.setText(name.toString())
        }

    // Get selected text for notes
    fun setIndivNotes(note: String) {
        widgetIndNote2.text = Editable.Factory.getInstance().newEditable(note)
    }

    // Get notes of individual
    var widgetIndivNote2: String
        get() = widgetIndNote2.text.toString()
        set(name) {
            widgetIndNote2.setText(name)
        }

}
