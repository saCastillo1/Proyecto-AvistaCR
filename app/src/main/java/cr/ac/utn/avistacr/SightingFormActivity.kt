package cr.ac.utn.avistacr

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import cr.ac.utn.avistacr.data.repository.RepositoryProvider
import cr.ac.utn.avistacr.domain.model.AnimalType
import cr.ac.utn.avistacr.domain.model.Location
import cr.ac.utn.avistacr.domain.model.Province
import cr.ac.utn.avistacr.domain.model.Sighting
import cr.ac.utn.avistacr.util.DateUtils
import cr.ac.utn.avistacr.util.DialogUtils
import cr.ac.utn.avistacr.util.FormField
import cr.ac.utn.avistacr.util.NavigationUtils
import cr.ac.utn.avistacr.util.labelRes
import cr.ac.utn.avistacr.viewmodel.SightingFormViewModel
import java.util.Calendar
import kotlinx.coroutines.launch

class SightingFormActivity : AppCompatActivity() {

    private lateinit var viewModel: SightingFormViewModel
    private lateinit var txtId: EditText
    private lateinit var imgPhoto: ImageView
    private lateinit var btnAddPhoto: Button
    private lateinit var txtSpecies: EditText
    private lateinit var txtScientificName: EditText
    private lateinit var spnType: Spinner
    private lateinit var txtDate: EditText
    private lateinit var txtPlace: EditText
    private lateinit var spnProvince: Spinner
    private lateinit var txtNotes: EditText

    private val animalTypes = AnimalType.entries
    private val provinces = Province.entries
    private var editingSighting: Sighting? = null
    private var isEditMode: Boolean = false
    private var selectedType: AnimalType? = null
    private var selectedProvince: Province? = null
    private var selectedDateMillis: Long = DateUtils.todayMillis()
    private var photoUri: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sighting_form)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = SightingFormViewModel(RepositoryProvider.getSightingRepository(this))

        txtId = findViewById(R.id.txtId_Form)
        imgPhoto = findViewById(R.id.imgPhoto_Form)
        btnAddPhoto = findViewById(R.id.btnAddPhoto_Form)
        txtSpecies = findViewById(R.id.txtSpecies_Form)
        txtScientificName = findViewById(R.id.txtScientificName_Form)
        spnType = findViewById(R.id.spnType_Form)
        txtDate = findViewById(R.id.txtDate_Form)
        txtPlace = findViewById(R.id.txtPlace_Form)
        spnProvince = findViewById(R.id.spnProvince_Form)
        txtNotes = findViewById(R.id.txtNotes_Form)
        val btnSearch = findViewById<ImageButton>(R.id.btnSearch_Form)
        val btnUseLocation = findViewById<Button>(R.id.btnUseLocation_Form)
        val btnPickOnMap = findViewById<Button>(R.id.btnPickOnMap_Form)
        val btnCancel = findViewById<Button>(R.id.btnCancel_Form)
        val btnSave = findViewById<Button>(R.id.btnSave_Form)

        setupSpinners()

        txtDate.setOnClickListener { showDatePicker() }

        btnAddPhoto.setOnClickListener { showPhotoSourceDialog() }
        btnUseLocation.setOnClickListener { showComingSoon() }
        btnPickOnMap.setOnClickListener { showComingSoon() }
        btnCancel.setOnClickListener { finish() }
        btnSave.setOnClickListener { confirmSave() }

        btnSearch.setOnClickListener(View.OnClickListener { view ->
            searchSighting(txtId.value())
        })

        showDate()
        showPhoto()
        showTitle()

        val sightingId = intent.getLongExtra(NavigationUtils.EXTRA_SIGHTING_ID, NavigationUtils.NO_ID)
        if (sightingId != NavigationUtils.NO_ID) {
            txtId.setText(sightingId.toString())
            searchSighting(sightingId.toString())
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        val inflater: MenuInflater = menuInflater
        inflater.inflate(R.menu.crud_actions, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        val menuDelete = menu!!.findItem(R.id.mnuDelete)
        menuDelete.isVisible = isEditMode
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.mnuSave -> {
                confirmSave()
                return true
            }
            R.id.mnuDelete -> {
                DialogUtils.showDialogCondition(this,
                    getString(R.string.dialog_delete_question)) {
                    deleteSighting()
                }
                return true
            }
            R.id.mnuCancel -> {
                cleanScreen()
                return true
            }
            else -> return super.onOptionsItemSelected(item)
        }
    }

    private fun setupSpinners() {
        val typeOptions = mutableListOf(getString(R.string.select_type))
        for (type in animalTypes) {
            typeOptions.add(getString(type.labelRes()))
        }
        spnType.adapter = createAdapter(typeOptions)

        val provinceOptions = mutableListOf(getString(R.string.select_province))
        for (province in provinces) {
            provinceOptions.add(getString(province.labelRes()))
        }
        spnProvince.adapter = createAdapter(provinceOptions)

        spnType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedType = if (position == 0) null else animalTypes[position - 1]
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spnProvince.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedProvince = if (position == 0) null else provinces[position - 1]
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun createAdapter(items: List<String>): ArrayAdapter<String> {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        return adapter
    }

    private fun confirmSave() {
        if (isEditMode) {
            DialogUtils.showDialogCondition(this,
                getString(R.string.dialog_update_question)) {
                saveSighting()
            }
        } else {
            saveSighting()
        }
    }

    private fun searchSighting(id: String) {
        lifecycleScope.launch {
            try {
                val sighting = viewModel.getSightingById(id.toLongOrNull() ?: NavigationUtils.NO_ID)
                if (sighting != null) {
                    editingSighting = sighting
                    isEditMode = true
                    txtId.isEnabled = false
                    fillForm(sighting)
                    showErrors(emptyMap())
                    showDate()
                    showPhoto()
                    showTitle()
                    invalidateOptionsMenu()
                } else {
                    Toast.makeText(this@SightingFormActivity, getString(R.string.error_sighting_not_found),
                        Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                cleanScreen()
                Toast.makeText(this@SightingFormActivity, e.message.toString(), Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun deleteSighting() {
        lifecycleScope.launch {
            try {
                val sighting = editingSighting ?: return@launch
                viewModel.deleteSighting(sighting.id)
                Toast.makeText(this@SightingFormActivity, getString(R.string.msg_sighting_deleted), Toast.LENGTH_LONG).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@SightingFormActivity, e.message.toString(), Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun cleanScreen() {
        editingSighting = null
        isEditMode = false
        selectedType = null
        selectedProvince = null
        selectedDateMillis = DateUtils.todayMillis()
        photoUri = null
        txtId.isEnabled = true
        txtId.setText("")
        txtSpecies.setText("")
        txtScientificName.setText("")
        spnType.setSelection(0)
        spnProvince.setSelection(0)
        txtPlace.setText("")
        txtNotes.setText("")
        showErrors(emptyMap())
        showDate()
        showPhoto()
        showTitle()
        invalidateOptionsMenu()
    }

    private fun showTitle() {
        if (isEditMode) {
            setTitle(R.string.title_edit_sighting)
        } else {
            setTitle(R.string.title_new_sighting)
        }
    }

    private fun fillForm(sighting: Sighting) {
        txtSpecies.setText(sighting.species)
        txtScientificName.setText(sighting.scientificName)
        selectedType = sighting.type
        spnType.setSelection(animalTypes.indexOf(sighting.type) + 1)
        selectedDateMillis = sighting.dateMillis
        selectedProvince = sighting.location.province
        spnProvince.setSelection(provinces.indexOf(sighting.location.province) + 1)
        txtPlace.setText(sighting.location.placeName)
        txtNotes.setText(sighting.notes)
        photoUri = sighting.photoUri
    }

    private fun EditText.value(): String = text.toString().trim()

    private fun saveSighting() {
        lifecycleScope.launch {
            try {
                val species = txtSpecies.value()
                val scientificName = txtScientificName.value()
                val place = txtPlace.value()
                val notes = txtNotes.value()
                val province = selectedProvince

                val location = if (place.isNotEmpty() && province != null) {
                    Location(
                        latitude = editingSighting?.location?.latitude ?: 0.0,
                        longitude = editingSighting?.location?.longitude ?: 0.0,
                        placeName = place,
                        province = province
                    )
                } else {
                    null
                }

                val errors = viewModel.validate(species, selectedType, selectedDateMillis, location, notes)
                showErrors(errors)

                val type = selectedType
                if (errors.isNotEmpty() || type == null || location == null) {
                    return@launch
                }

                val sighting = Sighting(
                    id = editingSighting?.id ?: 0,
                    species = species,
                    scientificName = scientificName,
                    type = type,
                    dateMillis = selectedDateMillis,
                    location = location,
                    notes = notes,
                    photoUri = photoUri
                )

                if (editingSighting == null) {
                    viewModel.saveSighting(sighting)
                    Toast.makeText(this@SightingFormActivity, getString(R.string.msg_sighting_saved), Toast.LENGTH_LONG).show()
                } else {
                    viewModel.updateSighting(sighting)
                    Toast.makeText(this@SightingFormActivity, getString(R.string.msg_sighting_updated), Toast.LENGTH_LONG).show()
                }
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@SightingFormActivity, e.message.toString(), Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showErrors(errors: Map<FormField, Int>) {
        txtSpecies.error = errors[FormField.SPECIES]?.let { getString(it) }
        txtDate.error = errors[FormField.DATE]?.let { getString(it) }
        txtPlace.error = errors[FormField.LOCATION]?.let { getString(it) }
        txtNotes.error = errors[FormField.NOTES]?.let { getString(it) }

        val typeError = errors[FormField.TYPE]
        if (typeError != null) {
            Toast.makeText(this, getString(typeError), Toast.LENGTH_LONG).show()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = selectedDateMillis

        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedDateMillis = DateUtils.toMillis(year, month + 1, dayOfMonth)
                txtDate.error = null
                showDate()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()
        datePickerDialog.show()
    }

    private fun showDate() {
        txtDate.setText(DateUtils.formatDate(selectedDateMillis))
    }

    private fun showPhoto() {
        val uri = photoUri
        if (uri != null) {
            imgPhoto.setImageURI(Uri.parse(uri))
            btnAddPhoto.setText(R.string.action_change_photo)
        } else {
            imgPhoto.setImageResource(android.R.drawable.ic_menu_gallery)
            btnAddPhoto.setText(R.string.action_add_photo)
        }
    }

    private fun showPhotoSourceDialog() {
        val options = arrayOf(
            getString(R.string.dialog_photo_camera),
            getString(R.string.dialog_photo_gallery)
        )

        val dialogBuilder = AlertDialog.Builder(this)
        dialogBuilder.setTitle(getString(R.string.dialog_photo_title))
            .setItems(options) { dialog, which ->
                showComingSoon()
            }
            .setNegativeButton(getString(R.string.action_cancel)) { dialog, id ->
                dialog.cancel()
            }
        dialogBuilder.create().show()
    }

    private fun showComingSoon() {
        Toast.makeText(this, getString(R.string.feature_coming_soon), Toast.LENGTH_SHORT).show()
    }
}