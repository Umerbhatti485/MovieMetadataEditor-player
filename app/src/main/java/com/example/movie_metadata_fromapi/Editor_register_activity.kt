package com.example.movie_metadata_fromapi

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.movie_metadata_fromapi.api.RetrofitClient
import com.example.movie_metadata_fromapi.data.RegisterRequest
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class Editor_register_activity: AppCompatActivity() {

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.editor_registor)
        val reg_username=findViewById<EditText>(R.id.et_reg_username)
        val reg_password=findViewById<EditText>(R.id.et_reg_password)
        val reg_confirm=findViewById<EditText>(R.id.et_reg_confirm)
        val editorREG=findViewById<RadioButton>(R.id.EditorReg)
        val userREG=findViewById<RadioButton>(R.id.UserReg)
        val group=findViewById<RadioGroup>(R.id.Radio_Role)

        val btn_register=findViewById<MaterialButton>(R.id.btn_register)
        val loginuser=findViewById<TextView>(R.id.txt_reg_login)

//        btn_register.setOnClickListener{
//            val username=reg_username.text.toString().trim()
//            val password=reg_password.text.toString().trim()
//            val confirm=reg_confirm.text.toString().trim()
//            if (username.isEmpty()||password.isEmpty()||confirm.isEmpty()){
//                Toast.makeText(this,"Please enter all fields",Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//
//            }
//            if (password!=confirm){
//                Toast.makeText(this,"Password does not match",Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//
//            }
//           // val request=RegisterRequest(username,password)//maybe change
//            val role=when{
//                editorREG.isChecked->"Editor"
//                userREG.isChecked->"User"
//                else->""
//
//            }
//            if(role.isEmpty()){
//                Toast.makeText(this,"Please select a role",Toast.LENGTH_SHORT).show()
//                return@setOnClickListener
//
//            }
//            val request=RegisterRequest(username,password,role)
//
//
//            lifecycleScope.launch {
//                try{
//                    val response= RetrofitClient.api.registerUser(request)
//                    if (response.success){
//                        Toast.makeText(this@Editor_register_activity,"Registration Successful",Toast.LENGTH_SHORT).show()
//                        finish()
//                    }
//                    else{
//                        Toast.makeText(this@Editor_register_activity,"Registration Failed",Toast.LENGTH_SHORT).show()
//
//                }
//
//                }catch (e:Exception){
//                    Toast.makeText(this@Editor_register_activity,"Error occured ${e.message}",Toast.LENGTH_SHORT).show()
//
//                }
//            }
//
//
//
//
//        }
        btn_register.setOnClickListener {

            val username = reg_username.text.toString().trim()
            val password = reg_password.text.toString().trim()
            val confirm = reg_confirm.text.toString().trim()

            val role = when {
                editorREG.isChecked -> "Editor"


                userREG.isChecked -> "User"
                else -> ""
            }

            if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()){
                Toast.makeText(this,"Please enter all fields",Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirm){
                Toast.makeText(this,"Password does not match",Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (role.isEmpty()){
                Toast.makeText(this,"Please select role",Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = RegisterRequest(username, password, role)

            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.api.registerUser(request)

                    if (response.success){
                        Toast.makeText(
                            this@Editor_register_activity,
                            "${response.username} Registered as ${response.role}",
                            Toast.LENGTH_SHORT
                        ).show()

                        finish()
                    } else {
                        Toast.makeText(
                            this@Editor_register_activity,
                            response.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } catch (e: Exception){
                    Toast.makeText(
                        this@Editor_register_activity,
                        "Error: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }



        loginuser.setOnClickListener{
            val intent=Intent(this,EditorLoginActivity::class.java)
            startActivity(intent)
            finish()



        }
        fun updateSelection() {
            if (editorREG.isChecked) {
                editorREG.setBackgroundResource(R.drawable.selected_button)
                userREG.setBackgroundResource(android.R.color.transparent)
            } else {
                userREG.setBackgroundResource(R.drawable.selected_button)
                editorREG.setBackgroundResource(android.R.color.transparent)
            }
        }

// default state
        updateSelection()

        group.setOnCheckedChangeListener { _, _ ->
            updateSelection()
        }




    }


}