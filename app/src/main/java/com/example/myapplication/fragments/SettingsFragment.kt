package com.example.myapplication.fragments

import android.annotation.SuppressLint
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.ContactsContract
import android.provider.MediaStore
import android.util.Log
import android.view.View
import androidx.activity.addCallback
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.myapplication.R
import com.example.myapplication.SingleActivity
import com.example.myapplication.databinding.SettingsFragmentBinding
import com.mobile.vedroid.kt.extensions.debugging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.File


val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsFragment : Fragment(R.layout.settings_fragment) {
    val LOGIN_KEY = stringPreferencesKey("login")
    val AGE_KEY = doublePreferencesKey("age")

    var uri : Uri? = null
    private var _binding: SettingsFragmentBinding? = null
    private val binding: SettingsFragmentBinding
        get() = _binding ?: throw RuntimeException()

    @SuppressLint("NewApi")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activity?.debugging("onViewCreated")
        _binding = SettingsFragmentBinding.bind(view)

        readFromExternalStorage()
        binding.deleteAllBackup.setOnClickListener{
            deleteAllBackups()
        }
        binding.btnDeleteBackup2.setOnClickListener {
            if (uri != null) {
                writeToInternalStorage(uri!!)
                deleteFromExternalStorage()
            }
            (activity as SingleActivity).showToast("Файл успешно удален")

        }
        binding.btnUpdateBackup.setOnClickListener {
            val content = readFromInternalStorage()
            writeToExternalStorage(content)
            (activity as SingleActivity).showToast("Файл успешно восстановлен")

        }
        val prefs = this.requireActivity().getSharedPreferences("pref", Context.MODE_PRIVATE)
        val backupName = prefs.getString("backup_name", "")
        val isMarriage = prefs.getBoolean("marriage", false)

        if (backupName != "") {
            binding.updateBackupNameInput.setText(backupName)
            binding.checkBox.setChecked(isMarriage)
        }

        val loginFlow: Flow<String> = requireContext().dataStore.data.map { preferences ->
            preferences[LOGIN_KEY] ?: ""
        }
        val ageFlow: Flow<Double> = requireContext().dataStore.data.map { preferences ->
            preferences[AGE_KEY] ?: 0.0
        }

        lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                loginFlow.collect { login ->
                    if (login != "") {
                        binding.newLoginInput.setText(login)
                    }
                }
            }
        }
        lifecycleScope.launch {

            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                ageFlow.collect { age ->
                    if (age != 0.0) {
                        binding.ageInput.setText(age.toString())
                    }
                }
            }
        }

        if (checkFileInInternalStorage()){
            binding.backupTxt.text="Резервная копия есть"

        }

        binding.btnUpdateData.setOnClickListener {
            lifecycleScope.launch {
                requireContext().dataStore.edit { settings ->
                    settings[LOGIN_KEY] = binding.newLoginInput.text.toString()
                    settings[AGE_KEY] = binding.ageInput.text.toString().toDouble()

                }

            }
            prefs.edit().putString("backup_name", binding.updateBackupNameInput.text.toString())
                .apply()

            prefs.edit().putBoolean("marriage",  binding.checkBox.isChecked)
                .apply()



            if (checkFileInInternalStorage()){
                val content = readFromInternalStorage()
                val filename = binding.updateBackupNameInput.text.toString()
                val file = File(requireContext().getFilesDir(), filename);
                file.delete()
                requireContext().openFileOutput(filename, Context.MODE_PRIVATE).use {
                        outputStream ->
                    outputStream.write(content.toByteArray())
                }
            }

        }

        requireActivity().onBackPressedDispatcher.addCallback(this) {
            activity?.debugging("Click to on board")
            findNavController().popBackStack(R.id.screen_onboard, false)
        }
    }
    fun deleteFromExternalStorage() {
            val resolver = requireContext().contentResolver
            try {
                val selection = MediaStore.MediaColumns.DISPLAY_NAME + " = ? "+" AND " + MediaStore.MediaColumns.RELATIVE_PATH + " = ?"
                val selectionArgs = arrayOf("11.txt" ,Environment.DIRECTORY_DOCUMENTS + "/MyDocuments/")

                resolver.delete(MediaStore.Files.getContentUri("external"), selection, selectionArgs)


            } catch (exception: Exception) {
                (activity as SingleActivity).showToast("Нет файла с резервной копией")

            }


    }




    fun writeToInternalStorage(uri : Uri){

        val filename = binding.updateBackupNameInput.text.toString()
        requireContext().contentResolver.openInputStream(uri)?.use { inputStream ->

            val content = inputStream.bufferedReader().readText()
            requireContext().openFileOutput(filename, Context.MODE_PRIVATE).use {
                    outputStream ->
                outputStream.write(content.toByteArray())
            }
            Log.d("FileContent", "Size: ${content}")
        }

    }
    fun readFromInternalStorage() : String {
        val filename = binding.updateBackupNameInput.text.toString()

        requireContext().openFileInput(filename).bufferedReader().useLines { lines
            ->
            val content = lines.joinToString("\n")

            return content

        }
    }
    fun checkFileInInternalStorage(): Boolean {
        val filename = binding.updateBackupNameInput.text.toString()
        println(filename)
        val file = File(requireContext().getFilesDir(), filename);
        println(file.toString())
        if (file.exists()){
            return true
        }
        return false
    }
    fun deleteAllBackups() {

        val dir : File = (requireContext().getFilesDir());
        for (file :File in dir.listFiles()!!){
            file.delete()
        }

    }
    fun readFromExternalStorage() {
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.RELATIVE_PATH,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_ADDED
        )
          val selection = MediaStore.MediaColumns.DISPLAY_NAME + " = ? "+" AND " + MediaStore.MediaColumns.RELATIVE_PATH + " = ?"
          val selectionArgs = arrayOf("11.txt" ,Environment.DIRECTORY_DOCUMENTS + "/MyDocuments/")
        requireContext().contentResolver.query(
            MediaStore.Files.getContentUri("external"),
            projection,
            selection, selectionArgs, null
        )?.use { cursor ->
            while (cursor.moveToNext()) {

                val name =
                    cursor.getString(
                        cursor.getColumnIndexOrThrow(
                            MediaStore.MediaColumns.DISPLAY_NAME
                        )
                    )
                val path =
                    cursor.getString(
                        cursor.getColumnIndexOrThrow(
                            MediaStore.MediaColumns.RELATIVE_PATH
                        )
                    )
                 val data =
                        cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                MediaStore.MediaColumns.DATE_ADDED
                            )
                        )
                    val id =
                        cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                MediaStore.MediaColumns._ID
                            )
                        )
                    val size =
                        cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                MediaStore.MediaColumns.SIZE
                            )
                        )
                    binding.filePath.text = "${binding.filePath.text}  $path"
                    binding.fileSize.text = "${binding.fileSize.text}  $size"
                    binding.fileName.text = "${binding.fileName.text}  $name"
                    binding.fileCreatedAt.text = "${binding.fileCreatedAt.text}  $data"
                    Log.d("FileContent", "Size: ${name}  ${path}")
                    uri = ContentUris.withAppendedId(MediaStore.Files.getContentUri("external"), id)



            }

        }
    }
    fun writeToExternalStorage(content:String){
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "11.txt");
            put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")

            put(MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DOCUMENTS + "/MyDocuments")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val resolver = requireContext().contentResolver
        val uri = resolver.insert(MediaStore.Files.getContentUri("external"), values);
        uri?.let {
            resolver.openOutputStream(it).use { stream ->
                stream?.write(content.toByteArray())
            }
            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(it, values, null, null)
        }
    }

        override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}