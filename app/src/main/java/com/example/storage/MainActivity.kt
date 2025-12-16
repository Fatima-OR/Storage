package com.example.storage

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStreamReader

class MainActivity : AppCompatActivity() {

    private lateinit var editTextFileName: EditText
    private lateinit var editTextFileContent: EditText
    private lateinit var buttonSave: Button
    private lateinit var buttonDelete: Button
    private lateinit var listView: ListView
    private lateinit var adapter: ArrayAdapter<String>
    private val fileList = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editTextFileName = findViewById(R.id.editTextFileName)
        editTextFileContent = findViewById(R.id.editTextFileContent)
        buttonSave = findViewById(R.id.buttonSave)
        buttonDelete = findViewById(R.id.buttonDelete)
        listView = findViewById(R.id.listView)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, fileList)
        listView.adapter = adapter

        refreshFileList()

        buttonSave.setOnClickListener {
            val fileName = editTextFileName.text.toString()
            val fileContent = editTextFileContent.text.toString()
            if (fileName.isNotEmpty()) {
                saveFile(fileName, fileContent)
            } else {
                Toast.makeText(this, "Veuillez entrer un titre pour la note", Toast.LENGTH_SHORT).show()
            }
        }

        buttonDelete.setOnClickListener {
            val fileName = editTextFileName.text.toString()
            if (fileName.isNotEmpty()) {
                showDeleteConfirmationDialog(fileName)
            } else {
                Toast.makeText(this, "Veuillez sélectionner une note à supprimer", Toast.LENGTH_SHORT).show()
            }
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            val fileName = fileList[position]
            val fileContent = readFile(fileName)
            editTextFileName.setText(fileName)
            editTextFileContent.setText(fileContent)
        }
    }

    private fun saveFile(fileName: String, fileContent: String) {
        try {
            val fos: FileOutputStream = openFileOutput(fileName, Context.MODE_PRIVATE)
            fos.write(fileContent.toByteArray())
            fos.close()
            Toast.makeText(this, "Note enregistrée", Toast.LENGTH_SHORT).show()
            refreshFileList()
            editTextFileName.text.clear()
            editTextFileContent.text.clear()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show()
        }
    }

    private fun readFile(fileName: String): String {
        var fileContent = ""
        try {
            val fis: FileInputStream = openFileInput(fileName)
            val isr = InputStreamReader(fis)
            val br = BufferedReader(isr)
            val sb = StringBuilder()
            var line: String?
            while (br.readLine().also { line = it } != null) {
                sb.append(line)
            }
            fileContent = sb.toString()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return fileContent
    }

    private fun deleteNote(fileName: String) {
        try {
            if (deleteFile(fileName)) {
                Toast.makeText(this, "Note supprimée", Toast.LENGTH_SHORT).show()
                refreshFileList()
                editTextFileName.text.clear()
                editTextFileContent.text.clear()
            } else {
                Toast.makeText(this, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDeleteConfirmationDialog(fileName: String) {
        AlertDialog.Builder(this)
            .setTitle("Supprimer la note")
            .setMessage("Êtes-vous sûr de vouloir supprimer cette note ?")
            .setPositiveButton("Oui") { _, _ ->
                deleteNote(fileName)
            }
            .setNegativeButton("Non", null)
            .show()
    }

    private fun refreshFileList() {
        fileList.clear()
        val files: Array<String> = applicationContext.fileList()
        fileList.addAll(files)
        adapter.notifyDataSetChanged()
    }
}