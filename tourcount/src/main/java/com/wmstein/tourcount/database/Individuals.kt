package com.wmstein.tourcount.database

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
 * Definitions for table 'Individuals'
 *
 * Created by wmstein for TourCount on 2016-04-20
 * Last edited in Java on 2022-03-25,
 * converted to Kotlin on 2023-07-05,
 * last edited on 2026-11-17
 **************************************************************************************************/

class Individuals {
    @JvmField
    var id = 0 // Integer
    @JvmField
    var count_id = 0 // Integer, count_id is deprecated -> function done by code (String)
    @JvmField
    var name = ""
    @JvmField
    var coord_x = 0.0 // latitude Double
    @JvmField
    var coord_y = 0.0 // longitude Double
    @JvmField
    var coord_z = 0.0 // height Double
    @JvmField
    var uncert = ""
    @JvmField
    var date_stamp = ""
    @JvmField
    var time_stamp = ""
    @JvmField
    var locality = ""
    @JvmField
    var sex = ""
    @JvmField
    var stadium = ""
    @JvmField
    var state_1_6 = 0 // Integer, takes numbers 0-6 with 0 translated to String "-"
    @JvmField
    var notes = ""
    @JvmField
    var icount = 0 // Integer
    @JvmField
    var icategory = 0 // Integer, 1 = ♂|♀, 2 = ♂, 3 = ♀, 4 = pupa, 5 = larva, 6 = ovo
    @JvmField
    var code = ""
}
