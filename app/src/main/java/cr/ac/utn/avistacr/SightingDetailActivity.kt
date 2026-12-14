package cr.ac.utn.avistacr

import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.avistacr.data.repository.RepositoryProvider
import cr.ac.utn.avistacr.util.DateUtils
import cr.ac.utn.avistacr.util.DialogUtils
import cr.ac.utn.avistacr.util.NavigationUtils
import cr.ac.utn.avistacr.util.labelRes
import cr.ac.utn.avistacr.util.showAnimalTypeTag
import cr.ac.utn.avistacr.viewmodel.SightingDetailViewModel
import kotlinx.coroutines.launch

class SightingDetailActivity : AppCompatActivity() {

    private lateinit var viewModel: SightingDetailViewModel
    private lateinit var imgPhoto: ImageView
    private lateinit var tvType: TextView
    private lateinit var tvSpecies: TextView
    private lateinit var tvScientificName: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvLocation: TextView
    private lateinit var tvNotes: TextView
    private var sightingId: Long = NavigationUtils.NO_ID
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sighting_detail)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = SightingDetailViewModel(RepositoryProvider.getSightingRepository(this))
        sightingId = intent.getLongExtra(NavigationUtils.EXTRA_SIGHTING_ID, NavigationUtils.NO_ID)

        imgPhoto = findViewById(R.id.imgPhoto_Detail)
        tvType = findViewById(R.id.tvType_Detail)
        tvSpecies = findViewById(R.id.tvSpecies_Detail)
        tvScientificName = findViewById(R.id.tvScientificName_Detail)
        tvDate = findViewById(R.id.tvDate_Detail)
        tvLocation = findViewById(R.id.tvLocation_Detail)
        tvNotes = findViewById(R.id.tvNotes_Detail)
        val btnViewOnMap = findViewById<Button>(R.id.btnViewOnMap_Detail)
        setTitle(R.string.title_sighting_detail)

        btnViewOnMap.setOnClickListener {
            NavigationUtils.openActivity(this, MapActivity::class.java)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        val inflater: MenuInflater = menuInflater
        inflater.inflate(R.menu.menu_sighting_detail, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_edit_item -> {
                NavigationUtils.openActivity(this, SightingFormActivity::class.java, sightingId)
                return true
            }
            R.id.action_delete_item -> {
                DialogUtils.showDialogCondition(this,
                    getString(R.string.dialog_delete_question)) {
                    deleteSighting()
                }
                return true
            }
            else -> return super.onOptionsItemSelected(item)
        }
    }

    override fun onResume() {
        super.onResume()
        loadSighting()
    }

    private fun loadSighting() {
        lifecycleScope.launch {
            try {
                val sighting = viewModel.getSightingById(sightingId)
                if (sighting == null) {
                    Toast.makeText(this@SightingDetailActivity, getString(R.string.error_sighting_not_found), Toast.LENGTH_LONG).show()
                    finish()
                    return@launch
                }

                tvType.showAnimalTypeTag(sighting.type)
                tvSpecies.text = sighting.species
                tvScientificName.text = sighting.scientificName
                tvScientificName.isVisible = sighting.scientificName.isNotBlank()
                tvDate.text = DateUtils.formatDate(sighting.dateMillis)
                tvLocation.text = getString(
                    R.string.place_and_province,
                    sighting.location.placeName,
                    getString(sighting.location.province.labelRes())
                )
                tvNotes.text = sighting.notes.ifBlank { "-" }

                val photoUri = sighting.photoUri
                if (photoUri != null) {
                    imgPhoto.setImageURI(Uri.parse(photoUri))
                } else {
                    imgPhoto.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            } catch (e: Exception) {
                Toast.makeText(this@SightingDetailActivity, e.message.toString(), Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun deleteSighting() {
        lifecycleScope.launch {
            try {
                viewModel.deleteSighting(sightingId)
                Toast.makeText(this@SightingDetailActivity, getString(R.string.msg_sighting_deleted), Toast.LENGTH_LONG).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@SightingDetailActivity, e.message.toString(), Toast.LENGTH_LONG).show()
            }
        }
    }
}