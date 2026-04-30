package com.example.operacionesapp

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.operacionesapp.config.GameLevel

class MainActivity : AppCompatActivity() {
    private lateinit var mainToolbar: Toolbar
    private lateinit var rgDifficulty: RadioGroup
    private lateinit var rbEasy: RadioButton
    private lateinit var rbMedium: RadioButton
    private lateinit var rbHard: RadioButton
    private lateinit var btnStart: Button
    private var selectedLevel = GameLevel.EASY


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        /*ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }*/
        initToolBar()
        initLevels()
    }

    private fun initLevels() {
        rgDifficulty=findViewById(R.id.rgDifficulty)
        rbEasy=findViewById(R.id.rbEasy)
        rbMedium=findViewById(R.id.rbMedium)
        rbHard=findViewById(R.id.rbHard)
        btnStart=findViewById(R.id.btnStart)
        rgDifficulty.setOnCheckedChangeListener { group, selectedRadio ->
            when(selectedRadio){
                R.id.rbEasy->{
                    selectedLevel = GameLevel.EASY
                }
                R.id.rbMedium->{
                    selectedLevel = GameLevel.MEDIUM
                }
                R.id.rbHard->{
                    selectedLevel = GameLevel.HARD
                }
            }
        }
        btnStart.setOnClickListener {
            if(rgDifficulty.checkedRadioButtonId==-1){
                Toast.makeText(this,"Selecciona un nivel",Toast.LENGTH_SHORT).show()
            }else{
                startGame()
            }
        }
    }

    fun startGame() {
        val intent = Intent(this, GameActivity::class.java)
        intent.putExtra("level", selectedLevel.name)
        startActivity(intent)
    }



    //Controlar el menú

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
        //return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            R.id.mnuHistory -> {
                startActivity(Intent(this, HistoryActivity::class.java))
            }
            R.id.mnuExit->{
                confirmExit()
            }
        }
        return true
    }

    private fun initToolBar(){
        mainToolbar=findViewById(R.id.mainToolbar)
        mainToolbar.setBackgroundColor(Color.BLUE)
        mainToolbar.setTitleTextColor(Color.WHITE)
        setSupportActionBar(mainToolbar)
    }

    private fun confirmExit(){
        val dialog= AlertDialog.Builder(this)
            .setTitle("Confirm Exit")
            .setMessage("Please, confirm exit")
            .setPositiveButton("Confirm", { dialog, x ->
                finish()
            })
            .setNegativeButton("Cancel", {dialog, x->
                dialog.dismiss()
            })
            .create()
        dialog.show()
    }


}