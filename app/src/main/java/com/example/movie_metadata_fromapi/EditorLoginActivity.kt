package com.example.movie_metadata_fromapi

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.movie_metadata_fromapi.api.RetrofitClient
import com.example.movie_metadata_fromapi.data.LoginRequest
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class EditorLoginActivity:AppCompatActivity() {


    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.editor_login)
        val editorusername=findViewById<EditText>(R.id.et_username)
        val editorpassword=findViewById<EditText>(R.id.et_password)
        val editorlogin=findViewById<RadioButton>(R.id.Editorlogin)
        val userlogin=findViewById<RadioButton>(R.id.Userlogin)
        val group=findViewById<RadioGroup>(R.id.login_Radio_Role)


        val login_btn=findViewById<MaterialButton>(R.id.btn_login)
        val editor_reg=findViewById<TextView>(R.id.text_editor)


        //default selected






        login_btn.setOnClickListener{
            val username=editorusername.text.toString().trim()
            val password=editorpassword.text.toString().trim()
            val role = when {
                editorlogin.isChecked -> "Editor"


                userlogin.isChecked -> "User"
                else -> ""
            }



            if (username.isEmpty()||password.isEmpty()){
                Toast.makeText(this,"Please enter username and password",Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (role.isEmpty()){
                Toast.makeText(this,"Please select role",Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            else{
                
                val request= LoginRequest(username,password,role)
                lifecycleScope.launch {
                    try{
                        val response= RetrofitClient.api.loginUser(request)
                        if (response.success){
                            Editor_login_session.saveUserId(this@EditorLoginActivity,response.userId,response.role)
                            Editor_login_session.saveUser(this@EditorLoginActivity,response.userId,response.role)
                            ///Editor_login_session.getRole(this@EditorLoginActivity,response.role)
                            Toast.makeText(this@EditorLoginActivity," ${response.username}  Login Successful as a ${response.role}",Toast.LENGTH_SHORT).show()

                            val intent=Intent(this@EditorLoginActivity,MovieGalleryActivity::class.java)
                            startActivity(intent)
                            finish()


                        }
                        else{
                            Toast.makeText(this@EditorLoginActivity,"${response.username} Login Failed as a ${response.role}",Toast.LENGTH_SHORT).show()
                        }

                    }
                    catch (e:Exception){
                        Toast.makeText(this@EditorLoginActivity,"Error occured ${e.message}",Toast.LENGTH_SHORT).show()
                        e.printStackTrace()
                }}
            }

        }
        editor_reg.setOnClickListener{
            val intent=Intent(this@EditorLoginActivity,Editor_register_activity::class.java)
            startActivity(intent)

        }
        fun updateSelection() {
            if (editorlogin.isChecked) {
                editorlogin.setBackgroundResource(R.drawable.selected_button)
                userlogin.setBackgroundResource(android.R.color.transparent)
            } else {
                userlogin.setBackgroundResource(R.drawable.selected_button)
                editorlogin.setBackgroundResource(android.R.color.transparent)
            }
        }

// default state
        updateSelection()

        group.setOnCheckedChangeListener { _, _ ->
            updateSelection()
        }


    }










    }






