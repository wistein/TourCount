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
 * ResultsIndividualWidget.kt is used by ShowResultsActivity
 *
 * Created by wmstein on 2018-02-22.
 * Last edited in Java on 2022-03-26,
 * converted to Kotlin on 2023-07-05,
 * last edited on 2026-11-21
 **************************************************************************************************/

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.RelativeLayout
import android.widget.TextView

import com.wmstein.tourcount.AutoFitText
import com.wmstein.tourcount.R
import com.wmstein.tourcount.database.Individuals

import java.util.Objects

class ResultsIndividualWidget(context: Context, attrs: AttributeSet?) :
    RelativeLayout(context, attrs) {
    private val txtIndLoc: TextView    // location
    private val txtIndSex: TextView    // gender
    private val txtIndStad: TextView   // stadium
    private val txtIndLa: TextView     // latitude
    private val txtIndLo: TextView     // longitude
    private val txtIndHeight: TextView // height
    private val txtIndTm: TextView     // time
    private val txtIndStat: TextView   // status
    val txtIndCnt: AutoFitText         // count
    private var phase123 = false // is imago ♂|♀, ♂ or ♀

    init {
        val inflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        Objects.requireNonNull(inflater)
            .inflate(R.layout.widget_list_individual, this, true)

        txtIndLoc = findViewById(R.id.txtIndLoc)
        txtIndSex = findViewById(R.id.txtIndSex)
        txtIndStad = findViewById(R.id.txtIndStad)
        txtIndLa = findViewById(R.id.txtIndLa)
        txtIndLo = findViewById(R.id.txtIndLo)
        txtIndHeight = findViewById(R.id.txtIndHeight)
        txtIndTm = findViewById(R.id.txtIndTm)
        txtIndStat = findViewById(R.id.txtIndStat)
        txtIndCnt = findViewById(R.id.txtIndCnt)
    }

    @SuppressLint("SetTextI18n")
    fun setIndividual(individual: Individuals) {
        // Locality
        txtIndLoc.text = individual.locality

        // Sexus
        txtIndSex.text = individual.sex

        // Stadium
        if (individual.stadium.isNotEmpty()) {
            // Imago: Im.; Pupa: Pu.; Larva: La.; Ovum: Ov.
            val sta = individual.stadium.substring(0, 2) + "."
            txtIndStad.text = sta
            phase123 = sta == "Im." // true for Imago
        } else txtIndStad.text = "-"

        // Latitude
        var slen: Int
        if (individual.coord_x == 0.0) {
            txtIndLa.text = "-"
        } else {
            val crdx = individual.coord_x.toString()
            slen = crdx.length
            if (slen > 8) {
                txtIndLa.text = crdx.substring(0, 8)
            } else {
                txtIndLa.text = crdx
            }
        }

        // Longitude
        if (individual.coord_y == 0.0) {
            txtIndLo.text = "-"
        } else {
            val crdy = individual.coord_y.toString()
            slen = crdy.length
            if (slen > 8) {
                txtIndLo.text = crdy.substring(0, 8)
            } else {
                txtIndLo.text = crdy
            }
        }

        // Height
        if (individual.coord_z == 0.0) {
            txtIndHeight.text = "-"
        } else {
            val crdz = individual.coord_z.toInt().toString()
            slen = crdz.length
            if (slen > 4) {
                txtIndHeight.text = crdz.substring(0, 4) + " m"
            } else {
                txtIndHeight.text = "$crdz m"
            }
        }

        // Time
        txtIndTm.text = individual.time_stamp

        // State
        val indStat = individual.state_1_6.toString()
        if (phase123) {
            if (indStat == "0") txtIndStat.text = "-" else txtIndStat.text =
                individual.state_1_6.toString()
        } else txtIndStat.text = "-"

        // Individual count
        val text = individual.icount.toString()
        txtIndCnt.text = text // In Kotlin EditText requires text as Editable?, not as String
    }

    fun getIndNotes(individual: Individuals): String {
        return individual.notes
    }

}
