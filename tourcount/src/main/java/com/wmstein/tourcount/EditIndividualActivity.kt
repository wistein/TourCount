package com.wmstein.tourcount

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
 * EditIndividualActivity is called from CountingActivity and collects additional info to an
 * individual's data record
 *
 * Created by wmstein on 2016-05-15,
 * last modification in Java an 2023-07-09,
 * converted to Kotlin on 2023-07-11,
 * last edited on 2026-11-21
 **************************************************************************************************/

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.ViewGroup.MarginLayoutParams
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.Toast

import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams

import com.wmstein.tourcount.TourCountApplication.Companion.heightNN
import com.wmstein.tourcount.TourCountApplication.Companion.lat
import com.wmstein.tourcount.TourCountApplication.Companion.lon
import com.wmstein.tourcount.TourCountApplication.Companion.tLocality
import com.wmstein.tourcount.TourCountApplication.Companion.uncertainty
import com.wmstein.tourcount.Utils.fromHtml
import com.wmstein.tourcount.database.Count
import com.wmstein.tourcount.database.CountDataSource
import com.wmstein.tourcount.database.Individuals
import com.wmstein.tourcount.database.IndividualsDataSource
import com.wmstein.tourcount.widgets.EditIndividualWidget

class EditIndividualActivity : AppCompatActivity() {
    private var individuals: Individuals? = null
    private var counts: Count? = null
    private var indivArea: LinearLayout? = null
    private var eiw: EditIndividualWidget? = null

    // Data sources
    private var individualsDataSource: IndividualsDataSource? = null
    private var countDataSource: CountDataSource? = null

    // Preferences
    private val prefs = TourCountApplication.getPrefs()
    private var awakePref = false
    private var brightPref = false // Option for full bright screen
    private var buttonSoundPref = false
    private var buttonVibPref = false
    private var gpsPref = false // Use GPS and Reverse Geocoding

    // Prepare sound service
    private var soundService: SoundService? = null

    // Prepare vibrator service
    private var vibrator: Vibrator? = null

    // Location info handling
    private var uncert = ""
    private var countId = 0
    private var indivId = 0
    private var indivAttr = 0 // 1 = ♂|♀, 2 = ♂, 3 = ♀, 4 = pupa, 5 = caterpillar, 6 = egg
    private var specName = ""

    // phase123 is true for state imago (♂|♀, ♂ or ♀), false for pupa, caterpillar or egg
    private var phase123 = false
    private var dateStamp = ""
    private var timeStamp = ""
    private var code = ""
    private var mesg = ""

    @SuppressLint("SourceLockedOrientationActivity", "DefaultLocale")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (IsRunningOnEmulator.DLOG || BuildConfig.DEBUG)
            Log.i(TAG, "102, onCreate")

        awakePref = prefs.getBoolean("pref_awake", true) // Keep screen on
        brightPref = prefs.getBoolean("pref_bright", true)
        buttonSoundPref = prefs.getBoolean("pref_button_sound", false)
        buttonVibPref = prefs.getBoolean("pref_button_vib", false)
        gpsPref = prefs.getBoolean("pref_gps", false) // Use GPS and Reverse Geocoding

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) // SDK 35+
        {
            enableEdgeToEdge()
        }
        setContentView(R.layout.activity_edit_individual)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.editIndividualScreen))
        { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Apply the insets as a margin to the view. This solution sets
            // only the bottom, left, and right dimensions, but you can apply whichever
            // insets are appropriate to your layout. You can also update the view padding
            // if that's more appropriate.
            v.updateLayoutParams<MarginLayoutParams> {
                topMargin = insets.top
                leftMargin = insets.left
                bottomMargin = insets.bottom
                rightMargin = insets.right
            }

            // Return CONSUMED if you don't want the window insets to keep passing
            // down to descendant views.
            WindowInsetsCompat.CONSUMED
        }

        // Set full brightness of screen
        if (brightPref) {
            val params = window.attributes
            params.screenBrightness = 1.0f
            window.attributes = params
        }

        if (awakePref)
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        indivArea = findViewById(R.id.edit_individual)

        // Make (+)-button sound
        if (buttonSoundPref) {
            soundService = SoundService(applicationContext)
            soundService!!.soundPlusButtonSound() // sound for (+)-button
        }

        // Prepare vibrator service
        if (buttonVibPref) {
            vibrator = applicationContext.getSystemService(Vibrator::class.java)
            buttonVib()
        }

        // Get parameters from CountingActivity
        val extras = intent.extras
        if (extras != null) {
            countId = extras.getInt("count_id")
            if (extras.getString("SName").toString() != "")
                specName = extras.getString("SName").toString()
            code = extras.getString("SCode").toString()
            dateStamp = extras.getString("date").toString()
            timeStamp = extras.getString("time").toString()
            indivAttr = extras.getInt("indivAtt")
        }

        uncert = if (lat != 0.0) {
            String.format("%f", uncertainty)
        } else {
            "-"
        }
    }
    // End of onCreate()

    override fun onResume() {
        super.onResume()

        if (IsRunningOnEmulator.DLOG || BuildConfig.DEBUG)
            Log.i(TAG, "183, onResume")

        // Clear any existing views
        indivArea!!.removeAllViews()

        // Set up the data sources
        individualsDataSource = IndividualsDataSource(this)
        individualsDataSource!!.open()

        countDataSource = CountDataSource(this)
        countDataSource!!.open()

        // Set title
        supportActionBar!!.title = specName

        counts = countDataSource!!.getCountById(countId)

        displayData()
    }
    // End of onResume()

    override fun onPause() {
        super.onPause()

        if (IsRunningOnEmulator.DLOG || BuildConfig.DEBUG)
            Log.i(TAG, "208, onPause")

        // Close the data sources
        individualsDataSource!!.close()
        countDataSource!!.close()
    }

    override fun onStop() {
        super.onStop()

        if (IsRunningOnEmulator.DLOG || BuildConfig.DEBUG)
            Log.i(TAG, "219, onStop")

        if (buttonSoundPref)
            soundService!!.releaseSoundP()

        if (awakePref) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    override fun onDestroy() {
        super.onDestroy()

        if (IsRunningOnEmulator.DLOG || BuildConfig.DEBUG)
            Log.i(TAG, "233, onDestroy")
    }

    // Display the editable data
    @SuppressLint("DefaultLocale")
    private fun displayData() {
        if (IsRunningOnEmulator.DLOG || BuildConfig.DEBUG) {
            Log.i(TAG, "240, displayData: $tLocality")
        }

        eiw = EditIndividualWidget(this, null)

        // Title for state
        eiw!!.setWidgetStadium1(getString(R.string.stadium) + ":")
        when (indivAttr) {
            1, 2, 3 -> {
                eiw!!.widgetStadium2 = getString(R.string.stadium_1)
                phase123 = true // stadium is imago
            }

            4 -> { // Pupa
                eiw!!.widgetStadium2 = getString(R.string.stadium_2)
                phase123 = false // is other stadium than imago
            }

            5 -> { // Larva
                eiw!!.widgetStadium2 = getString(R.string.stadium_3)
                phase123 = false
            }

            6 -> { // Egg
                eiw!!.widgetStadium2 = getString(R.string.stadium_4)
                phase123 = false
            }
        }

        if (phase123) {
            eiw!!.widgetState1(true) // headline status
            eiw!!.setWidgetState1(getString(R.string.status123) + ":")
            eiw!!.widgetState2(true) // state
            eiw!!.setWidgetState2("")
        } else {
            eiw!!.widgetState1(false)
            eiw!!.setWidgetState2("-")
            eiw!!.widgetState2(false)
        }

        var latStr = "-"
        if (lat != 0.0)
            latStr = String.format("%.6f", lat)

        var lonStr = "-"
        if (lon != 0.0)
            lonStr = String.format("%.6f", lon)

        // Title and value for individual counts
        eiw!!.setWidgetCount1(getString(R.string.count1) + ":")
        eiw!!.widgetCount2 = 1

        // Title and value for individual notes
        eiw!!.setWidgetIndivNote1(getString(R.string.note) + ":")
        eiw!!.widgetIndivNote2 = ""

        // Title and value for latitude
        eiw!!.setWidgetXCoord1(getString(R.string.xcoord))
        eiw!!.setWidgetXCoord2(latStr)

        // Title and value for longitude
        eiw!!.setWidgetYCoord1(getString(R.string.ycoord))
        eiw!!.setWidgetYCoord2(lonStr)

        // Title for height
        eiw!!.setWidgetZCoord1(getString(R.string.zcoord))

        // Title for locality
        eiw!!.setWidgetLocality1(getString(R.string.locality) + ":")

        // Values for locality and height
        if (gpsPref) {
            eiw!!.widgetLocality2 = tLocality

            if (heightNN != 0.0) {
                // Set widget string from the double value of heightNN
                eiw!!.setWidgetZCoord2(String.format("%.0f", heightNN))
            }
        } else {
            eiw!!.widgetLocality2 = ""
        }

        indivArea!!.addView(eiw)
    }
    // End of displayData()

    // Save individual data
    @SuppressLint("DefaultLocale")
    private fun saveData(): Boolean {
        var hgt = 0.0

        // Get manual height input if to correct GPS height or to edit height without GPS
        val ht = eiw!!.getWidgetZCoord2()
        if (ht.isNotEmpty() && ht != "" && ht != "-")
            hgt = ht.toDouble()

        indivId = individualsDataSource!!.saveIndividual(
            individualsDataSource!!.createIndividuals(
                countId,
                specName,
                lat,
                lon,
                hgt,
                uncert,
                dateStamp,
                timeStamp,
                eiw!!.widgetLocality2,
                code
            )
        )
        individuals = individualsDataSource!!.getIndividual(indivId)

        // Locality from reverse geocoding in CountingActivity (or manual input)
        individuals!!.locality = eiw!!.widgetLocality2

        // Uncertainty
        if (lat != 0.0) {
            individuals!!.uncert = uncert
        } else {
            individuals!!.uncert = "-"
        }

        // Stadium
        individuals!!.stadium = eiw!!.widgetStadium2

        // State_1-6
        val newState0 = eiw!!.widgetState2
        if (newState0 == "-" || newState0 == "")
            individuals!!.state_1_6 = 0
        else {
            val newState = newState0.toInt()
            if (newState in 0..6) {
                individuals!!.state_1_6 = newState
            } else {
                mesg = getString(R.string.valState)
                Toast.makeText( // orange
                    applicationContext,
                    fromHtml("<font color='#ff6000'><b>$mesg</b></font>"),
                    Toast.LENGTH_LONG
                ).show()
                return false
            }
        }

        // Number of individuals
        val newCount = eiw!!.widgetCount2
        if (newCount > 0) // valid positive newCount
        {
            when (indivAttr) {
                1 -> {
                    // ♂|♀
                    counts!!.count_f1i += newCount
                    individuals!!.icount = newCount
                    individuals!!.sex = "-"
                    individuals!!.icategory = 1
                    countDataSource!!.saveCountf1i(counts!!)
                }

                2 -> {
                    // ♂
                    counts!!.count_f2i += newCount
                    individuals!!.icount = newCount
                    individuals!!.sex = "m"
                    individuals!!.icategory = 2
                    countDataSource!!.saveCountf2i(counts!!)
                }

                3 -> {
                    // ♀
                    counts!!.count_f3i += newCount
                    individuals!!.icount = newCount
                    individuals!!.sex = "f"
                    individuals!!.icategory = 3
                    countDataSource!!.saveCountf3i(counts!!)
                }

                4 -> {
                    // Pupa
                    counts!!.count_pi += newCount
                    individuals!!.icount = newCount
                    individuals!!.sex = "-"
                    individuals!!.icategory = 4
                    countDataSource!!.saveCountpi(counts!!)
                }

                5 -> {
                    // Larva
                    counts!!.count_li += newCount
                    individuals!!.icount = newCount
                    individuals!!.sex = "-"
                    individuals!!.icategory = 5
                    countDataSource!!.saveCountli(counts!!)
                }

                6 -> {
                    // Egg
                    counts!!.count_ei += newCount
                    individuals!!.icount = newCount
                    individuals!!.sex = "-"
                    individuals!!.icategory = 6
                    countDataSource!!.saveCountei(counts!!)
                }
            }

            // Notes
            val newNotes = eiw!!.widgetIndivNote2
            if (newNotes != "") {
                individuals!!.notes = newNotes
            }

            individualsDataSource!!.saveIndividual(individuals)
        } else {
            // newCount <= 0
            mesg = getString(R.string.warnCount)
            Toast.makeText( // orange
                this,
                fromHtml("<font color='#ff6000'><b>$mesg</b></font>"),
                Toast.LENGTH_LONG
            ).show()
            return false // forces input newCount > 0
        }
        return true
    }
    // End of saveData()

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        menuInflater.inflate(R.menu.edit_individual, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle action bar item clicks here.
        val id = item.itemId
        if (id == R.id.menuSaveExit) {
            if (saveData()) {
                finish()
            }
            return true
        } else if (id == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    fun buttonVib() {
        if (Build.VERSION.SDK_INT >= 31) {
            vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
        } else {
            vibrator?.vibrate(
                VibrationEffect.createOneShot(
                    200,
                    VibrationEffect.DEFAULT_AMPLITUDE
                )
            )
            vibrator?.cancel()
        }
    }

    companion object {
        private const val TAG = "EditIndivAct"
    }

}
