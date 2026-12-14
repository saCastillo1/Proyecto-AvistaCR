package cr.ac.utn.avistacr

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.avistacr.data.repository.RepositoryProvider
import cr.ac.utn.avistacr.domain.model.AnimalType
import cr.ac.utn.avistacr.util.labelRes
import cr.ac.utn.avistacr.viewmodel.MapViewModel
import kotlinx.coroutines.launch

class MapActivity : AppCompatActivity() {

    private lateinit var viewModel: MapViewModel
    private lateinit var tvCount: TextView
    private val animalTypes = AnimalType.entries
    private var selectedType: AnimalType? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_map)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = MapViewModel(RepositoryProvider.getSightingRepository(this))

        tvCount = findViewById(R.id.tvCount_Map)
        val spnType = findViewById<Spinner>(R.id.spnType_Map)

        val typeOptions = mutableListOf(getString(R.string.filter_type_all))
        for (type in animalTypes) {
            typeOptions.add(getString(type.labelRes()))
        }
        val typeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, typeOptions)
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnType.adapter = typeAdapter

        spnType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedType = if (position == 0) null else animalTypes[position - 1]
                refreshMap()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        findViewById<Button>(R.id.btnBack_Map).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        refreshMap()
    }

    private fun refreshMap() {
        lifecycleScope.launch {
            try {
                val sightings = viewModel.getSightings(selectedType)
                tvCount.text = getString(R.string.sighting_count, sightings.size)
            } catch (e: Exception) {
                Toast.makeText(this@MapActivity, e.message.toString(), Toast.LENGTH_LONG).show()
            }
        }
    }
}
