package com.example.myapplication.fragments


import android.annotation.SuppressLint
import android.content.ContentValues
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import androidx.activity.addCallback
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.myapplication.App
import com.example.myapplication.R
import com.example.myapplication.SingleActivity
import com.example.myapplication.databinding.HomeFragmentBinding
import com.example.myapplication.entities.CharacterEntity
import com.example.myapplication.model.Character
import com.example.myapplication.network.RetrofitNetworkApi
import com.example.myapplication.network.RetrofitService
import com.example.myapplication.presentation.ApiResponseAdapter
import com.mobile.vedroid.kt.extensions.debugging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.collections.map

class HomeFragment : Fragment (R.layout.home_fragment) {
    private var _retrofitApi: RetrofitNetworkApi? = null
    private val retrofitApi get() = _retrofitApi!!
    private lateinit var _retrofitService: RetrofitService

    private var _binding: HomeFragmentBinding? = null
    private val binding: HomeFragmentBinding
        get() = _binding ?: throw RuntimeException()

    @SuppressLint("SetTextI18n", "NewApi")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _binding = HomeFragmentBinding.bind(view)
        _retrofitService = RetrofitService()
        debugging("Home Fragment - onViewCreated")
        requireActivity().onBackPressedDispatcher.addCallback(this) {
            debugging("Click to on board")
            findNavController().popBackStack(R.id.screen_onboard,false)
        }
        checkData()

        binding.btnDeleteData.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {

                ((activity as SingleActivity).application as App).getDb()
                    .characterDao()
                    .deleteAllCharacters();
            }
        }
        binding.btnDownloadData.setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {

                val lastCharacter = ((activity as SingleActivity).application as App).getDb()
                    .characterDao()
                    .getLastPageCharacter();
                val lastPage :Int
                if (lastCharacter == null){
                    lastPage=1
                }
                else{
                    lastPage = lastCharacter.page + 1
                }

                try {
                    _retrofitService.getCharacters(lastPage).let {
                        if (it.isSuccessful && it.body() != null) {
                            if (it.body()!!.isEmpty()){
                                lifecycleScope.launch(Dispatchers.IO) {
                                    ((activity as SingleActivity).application as App).getDb()
                                        .characterDao()
                                        .deleteAllCharacters();
                                }
                                (activity as SingleActivity).showToast("Все данные загружены. Начните загрузку заново")
                            }
                            else{

                            val characterEntities = it.body()!!.map { char ->
                                CharacterEntity(name = char.name, born = char.born, culture = char.culture, page = lastPage)
                            }
                            lifecycleScope.launch(Dispatchers.IO) {

                                ((activity as SingleActivity).application as App).getDb()
                                    .characterDao()
                                    .insertAll(characterEntities);
                            }
                            }
                        } else {
                            (activity as SingleActivity).showToast("Пустой ответ от сервера")
                            debugging("Пустой ответ от сервера")
                        }
                    }
                } catch (exception: Exception) {
                    debugging("Ошибка запроса к серверу")

                    (activity as SingleActivity).showToast("Ошибка запроса к серверу")
                }
            }

        }
        binding.btnUpdateData.setOnClickListener {
            lifecycleScope.launch {
                try {

                    _retrofitService.getCharacters(11).let {
                        if (it.isSuccessful && it.body() != null) {
                            val characterEntities = it.body()!!.map { char ->
                                CharacterEntity(name = char.name, born = char.born, culture = char.culture, page = 11)
                            }
                            lifecycleScope.launch(Dispatchers.IO) {

                                    ((activity as SingleActivity).application as App).getDb()
                                        .characterDao()
                                        .deleteAllCharacters();
                                ((activity as SingleActivity).application as App).getDb()
                                    .characterDao()
                                    .insertAll(characterEntities);
                            }
                        } else {
                            (activity as SingleActivity).showToast("Пустой ответ от сервера")
                            debugging("Пустой ответ от сервера")
                        }
                    }
                } catch (exception: Exception) {
                    debugging("Ошибка запроса к серверу")

                    (activity as SingleActivity).showToast("Ошибка запроса к серверу")
                }
            }
        }





    }
    fun checkData(){
        lifecycleScope.launch(Dispatchers.IO) {

            val characters =
                ((activity as SingleActivity).application as App).getDb().characterDao()
                    .getAllCharacters();
            characters.collect {
                if (it.isEmpty()){
                    (activity as SingleActivity).runOnUiThread(object : Runnable {
                        override fun run() {
                            lifecycleScope.launch {
                                displayAllCharactersFromRetrofit()

                            }
                        }
                    })
                }else {

                    val characterModels = it.map { entity ->
                        Character(name = entity.name, born = entity.born, culture = entity.culture)
                    }
                    (activity as SingleActivity).runOnUiThread(object : Runnable {
                        override fun run() {
                            lifecycleScope.launch {
                                binding.userList.adapter = ApiResponseAdapter(characterModels)

                            }
                        }


                    })

                }
            }
        }
    }
    suspend fun displayAllCharactersFromRetrofit(){
            try {

                _retrofitService.getCharacters(11).let {
                    if (it.isSuccessful && it.body() != null) {

                        binding.userList.adapter = ApiResponseAdapter(it.body()!!)
                        writeToExternalStorage(it.body()!!.toString())
                    } else {
                        (activity as SingleActivity).showToast("Пустой ответ от сервера")

                        debugging("Пустой ответ от сервера")
                        binding.userList.adapter = ApiResponseAdapter(emptyList())
                    }
                }
            } catch (exception: Exception) {
                debugging(exception.toString())

                debugging("Ошибка запроса к серверу")

                (activity as SingleActivity).showToast("Ошибка запроса к серверу")
                binding.userList.adapter = ApiResponseAdapter(emptyList())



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
        debugging("Home Fragment - onDestroy")

        _binding = null
    }


}