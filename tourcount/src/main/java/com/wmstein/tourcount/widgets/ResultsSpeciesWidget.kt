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
 * ResultsSpeciesWidget shows count info area for a species
 * by ShowResultsActivity on the results page
 *
 * Created for TourCount by wmstein on 15.03.2016
 * Last edited in Java on 2020-10-18,
 * converted to Kotlin on 2023-07-05,
 * last edited on 2026-11-23
 **************************************************************************************************/

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView

import com.wmstein.tourcount.R
import com.wmstein.tourcount.database.Count

import java.util.Objects

class ResultsSpeciesWidget(context: Context, attrs: AttributeSet?) : RelativeLayout(context, attrs) {
    private val txtSpecName: TextView
    private val txtSpecNameG: TextView
    private val picSpecies: ImageView
    private val specCount: TextView
    private val specCountf1i: TextView
    private val specCountf2i: TextView
    private val specCountf3i: TextView
    private val specCountpi: TextView
    private val specCountli: TextView
    private val specCountei: TextView
    private val txtSpecRem: TextView
    private val txtSpecRemT: TextView
    private var specNotes = ""

    init {
        val inflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        Objects.requireNonNull(inflater)
            .inflate(R.layout.widget_list_species, this, true)

        txtSpecName = findViewById(R.id.txtSpecName)
        txtSpecNameG = findViewById(R.id.txtSpecNameG)
        txtSpecRemT = findViewById(R.id.txtSpecRemT)
        txtSpecRem = findViewById(R.id.txtSpecRem)
        specCount = findViewById(R.id.specCount)
        specCountf1i = findViewById(R.id.specCountf1i)
        specCountf2i = findViewById(R.id.specCountf2i)
        specCountf3i = findViewById(R.id.specCountf3i)
        specCountpi = findViewById(R.id.specCountpi)
        specCountli = findViewById(R.id.specCountli)
        specCountei = findViewById(R.id.specCountei)
        picSpecies = findViewById(R.id.picSpecies)
    }

    // Set the species counts widget with
    //   species names (scientific and local), picture,
    //   species note (if available) and
    //   counts for all species categories
    @SuppressLint("DiscouragedApi", "SetTextI18n")
    fun setCount(spec: Count) {
        val rName = "p" + spec.code // species picture resource name
        val resId = resources.getIdentifier(rName, "drawable", context.packageName)
        if (resId != 0) {
            picSpecies.setImageResource(resId)
        }

        val spCount = (spec.count_f1i + spec.count_f2i + spec.count_f3i + spec.count_pi
                + spec.count_li + spec.count_ei)
        txtSpecName.text = spec.name
        if (spec.name_g.isNotEmpty()) {
            txtSpecNameG.text = spec.name_g
        } else {
            txtSpecNameG.text = ""
        }

        val sNote = spec.notes
        // check species notes for "0" to set the count red
        if (sNote == "0")
            specCount.setTextColor(Color.RED)
        specCount.text = spCount.toString()

        if (sNote.isNotEmpty()) {
            txtSpecRem.text = sNote
            txtSpecRem.visibility = VISIBLE
            txtSpecRemT.visibility = VISIBLE
            specNotes = sNote
        }

        if (spec.count_f1i > 0) specCountf1i.text = spec.count_f1i.toString()
        if (spec.count_f2i > 0) specCountf2i.text = spec.count_f2i.toString()
        if (spec.count_f3i > 0) specCountf3i.text = spec.count_f3i.toString()
        if (spec.count_pi > 0) specCountpi.text = spec.count_pi.toString()
        if (spec.count_li > 0) specCountli.text = spec.count_li.toString()
        if (spec.count_ei > 0) specCountei.text = spec.count_ei.toString()
    }

    // Parameter spec.* for use in ShowResultsActivity
    fun getSpecNotes(spec: Count): String {
        return if (spec.notes.isNotEmpty())
            specNotes
        else
            ""
    }

    fun getSpecCountf1i(spec: Count): Int {
        return spec.count_f1i
    }

    fun getSpecCountf2i(spec: Count): Int {
        return spec.count_f2i
    }

    fun getSpecCountf3i(spec: Count): Int {
        return spec.count_f3i
    }

    fun getSpecCountpi(spec: Count): Int {
        return spec.count_pi
    }

    fun getSpecCountli(spec: Count): Int {
        return spec.count_li
    }

    fun getSpecCountei(spec: Count): Int {
        return spec.count_ei
    }

    fun getSpecname(newcount: Count): String {
        return newcount.name
    }

}
