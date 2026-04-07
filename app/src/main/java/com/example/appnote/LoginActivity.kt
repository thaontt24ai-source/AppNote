package com.example.appnote

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // khởi tạo firebase auth
        auth = FirebaseAuth.getInstance()

        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val email = edtEmail.text.toString()
            val password = edtPassword.text.toString()

            // kiểm tra rỗng
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Nhập đủ thông tin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // LOGIN FIREBASE
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {

                        // 🔥 Lấy UID
                        val uid = auth.currentUser!!.uid

                        // 🔥 Kết nối database
                        val db = com.google.firebase.database.FirebaseDatabase.getInstance().reference

                        // 🔥 Lấy role từ Firebase
                        db.child("users").child(uid).get()
                            .addOnSuccessListener { snapshot ->

                                // kiểm tra có tồn tại không
                                if (!snapshot.exists()) {
                                    Toast.makeText(this, "Không tìm thấy user", Toast.LENGTH_SHORT).show()
                                    return@addOnSuccessListener
                                }

                                val role = snapshot.child("role").value.toString()

                                // 🔥 PHÂN QUYỀN
                                if (role == "admin") {
                                    Toast.makeText(this, "Admin", Toast.LENGTH_SHORT).show()
                                    startActivity(Intent(this, MainActivity::class.java))
                                } else {
                                    Toast.makeText(this, "User", Toast.LENGTH_SHORT).show()
                                    startActivity(Intent(this, UserActivity::class.java))
                                }

                                finish()
                            }

                    } else {
                        Toast.makeText(this, "Sai tài khoản hoặc mật khẩu", Toast.LENGTH_SHORT).show()
                    }
                }
        }
    }
}