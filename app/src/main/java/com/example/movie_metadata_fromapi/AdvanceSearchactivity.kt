//package com.example.movie_metadata_fromapi
//
//import android.os.Bundle
//import androidx.appcompat.app.AppCompatActivity
//import com.google.android.material.button.MaterialButton
//import com.google.android.material.chip.ChipGroup
//
//class Advance_Search_Activity: AppCompatActivity() {
//    lateinit var event:ChipGroup
//    lateinit var people:ChipGroup
//    lateinit var location:ChipGroup
////    lateinit var fromDate:com.google.android.material.button.MaterialButton
////    lateinit var toDate:com.google.android.material.button.MaterialButton
////    lateinit var apply:com.google.android.material.button.MaterialButton
//
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.advance_search)
//        event=findViewById(R.id.eventchip)
//        people=findViewById(R.id.peoplechip)
//        location=findViewById(R.id.locationchip)
//        val fromdate=findViewById<MaterialButton>(R.id.btnFromDate)
//        val todate=findViewById<MaterialButton>(R.id.btnToDate)
//        val apply=findViewById<MaterialButton>(R.id.btnApply)
//
//
//
//
//
//
//
//
//    }
//}

package com.example.movie_metadata_fromapi

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.movie_metadata_fromapi.api.RetrofitClient
import com.example.movie_metadata_fromapi.data.FilterFields
import com.example.movie_metadata_fromapi.data.MovieResponse
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.launch

class Advance_Search_Activity : AppCompatActivity() {

    private lateinit var eventChipGroup: ChipGroup
    private lateinit var peopleChipGroup: ChipGroup
    private lateinit var locationChipGroup: ChipGroup
    private lateinit var btnApply: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.advance_search)

        eventChipGroup = findViewById(R.id.eventchip)
        peopleChipGroup = findViewById(R.id.peoplechip)
        locationChipGroup = findViewById(R.id.locationchip)
        btnApply = findViewById(R.id.btnApply)

        // Make chips checkable
        setupChipGroup(eventChipGroup)
        setupChipGroup(peopleChipGroup)
        setupChipGroup(locationChipGroup)

        btnApply.setOnClickListener {
            val selectedEvents = getSelectedChips(eventChipGroup)
            val selectedPeople = getSelectedChips(peopleChipGroup)
            val selectedLocations = getSelectedChips(locationChipGroup)

            if (selectedEvents.isEmpty() && selectedPeople.isEmpty() && selectedLocations.isEmpty()) {
                Toast.makeText(this, "Select at least one filter", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            callAdvanceFilterApi(selectedEvents, selectedPeople, selectedLocations)
        }
    }

    // Make chips checkable
    private fun setupChipGroup(chipGroup: ChipGroup) {
        for (i in 0 until chipGroup.childCount) {
            val chip = chipGroup.getChildAt(i) as Chip
            chip.isCheckable = true
        }
    }

    // Get selected chips
    private fun getSelectedChips(chipGroup: ChipGroup): List<String> {
        val selected = mutableListOf<String>()
        for (i in 0 until chipGroup.childCount) {
            val chip = chipGroup.getChildAt(i) as Chip
            if (chip.isChecked && chip.text != "+ Add") {
                selected.add(chip.text.toString())
            }
        }
        return selected
    }

    // Call backend
    private fun callAdvanceFilterApi(events: List<String>, people: List<String>, locations: List<String>) {
        val api = RetrofitClient.api
        val filter = FilterFields(
            events = events,
            people = people,
            locations = locations
        )

        lifecycleScope.launch {
            try {
                val result: List<MovieResponse> = api.advanceFilter(filter)
                if (result.isEmpty()) {
                    Toast.makeText(this@Advance_Search_Activity, "No movies found", Toast.LENGTH_SHORT).show()
                } else {
                    // Pass Serializable list to next activity
                    val intent = Intent(this@Advance_Search_Activity, MovieGalleryActivity::class.java)
                    intent.putExtra("movies", ArrayList(result)) // Serializable works
                    startActivity(intent)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@Advance_Search_Activity, "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}