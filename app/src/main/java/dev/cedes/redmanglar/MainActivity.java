package dev.cedes.redmanglar;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "AuthActivity";

    // Componentes de la UI
    private EditText editTextEmail, editTextPassword;
    private Button buttonLogin, buttonRegister, buttonLogout;
    private ProgressBar progressBar;
    private TextView textViewStatus;

    // Instancia de Firebase Authentication
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. Inicializar Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // 2. Referencias a los componentes de la UI
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonRegister = findViewById(R.id.buttonRegister);
        buttonLogout = findViewById(R.id.buttonLogout);
        progressBar = findViewById(R.id.progressBar);
        textViewStatus = findViewById(R.id.textViewStatus);

        // 3. Asignar Listeners a los botones
        buttonLogin.setOnClickListener(v -> signInUser());
        buttonRegister.setOnClickListener(v -> registerUser());
        buttonLogout.setOnClickListener(v -> signOutUser());
    }

    /**
     * Se llama cuando la actividad está a punto de hacerse visible.
     * Aquí verificamos si hay un usuario logueado.
     */
    @Override
    public void onStart() {
        super.onStart();
        // Verifica si el usuario actual no es nulo
        FirebaseUser currentUser = mAuth.getCurrentUser();
        updateUI(currentUser);
    }

    /**
     * Intenta registrar un nuevo usuario con correo y contraseña.
     */
    private void registerUser() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty() || password.length() < 6) {
            Toast.makeText(this, "Asegúrate de ingresar un correo y una contraseña de 6 o más caracteres.", Toast.LENGTH_LONG).show();
            return;
        }

        showLoading(true);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        showLoading(false);
                        if (task.isSuccessful()) {
                            // Registro exitoso, actualiza la UI
                            Log.d(TAG, "Registro exitoso.");
                            FirebaseUser user = mAuth.getCurrentUser();
                            Toast.makeText(MainActivity.this, "¡Registro Exitoso! Bienvenido a Red Manglar.", Toast.LENGTH_SHORT).show();
                            updateUI(user);
                        } else {
                            // Si el registro falla, muestra un mensaje al usuario
                            Log.w(TAG, "Fallo en el registro.", task.getException());
                            String errorMessage = task.getException() != null ? task.getException().getMessage() : "Error desconocido.";
                            Toast.makeText(MainActivity.this, "Fallo en el registro: " + errorMessage, Toast.LENGTH_LONG).show();
                            updateUI(null);
                        }
                    }
                });
    }

    /**
     * Intenta iniciar sesión con correo y contraseña existentes.
     */
    private void signInUser() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Ingresa tu correo y contraseña.", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        showLoading(false);
                        if (task.isSuccessful()) {
                            // Inicio de sesión exitoso, actualiza la UI
                            Log.d(TAG, "Inicio de sesión exitoso.");
                            FirebaseUser user = mAuth.getCurrentUser();
                            Toast.makeText(MainActivity.this, "¡Acceso concedido! Comandante listo.", Toast.LENGTH_SHORT).show();
                            updateUI(user);
                        } else {
                            // Si el inicio de sesión falla, muestra un mensaje al usuario
                            Log.w(TAG, "Fallo en el inicio de sesión.", task.getException());
                            Toast.makeText(MainActivity.this, "Fallo en el inicio de sesión. Credenciales inválidas.", Toast.LENGTH_LONG).show();
                            updateUI(null);
                        }
                    }
                });
    }

    /**
     * Cierra la sesión del usuario actual.
     */
    private void signOutUser() {
        mAuth.signOut();
        Toast.makeText(this, "Sesión cerrada. ¡Hasta pronto!", Toast.LENGTH_SHORT).show();
        updateUI(null);
    }

    /**
     * Muestra/Oculta la barra de progreso.
     */
    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        buttonLogin.setEnabled(!isLoading);
        buttonRegister.setEnabled(!isLoading);
        // Deshabilitar campos de texto durante la carga
        editTextEmail.setEnabled(!isLoading);
        editTextPassword.setEnabled(!isLoading);
    }

    /**
     * Actualiza la interfaz de usuario basándose en el estado de autenticación.
     */
    private void updateUI(FirebaseUser user) {
        if (user != null) {
            // Usuario logueado (Muestra el estado y el botón de cerrar sesión)
            textViewStatus.setText("¡Logueado como: " + user.getEmail() + "\nUID: " + user.getUid());
            buttonLogout.setVisibility(View.VISIBLE);

            // Ocultar formulario de login
            editTextEmail.setVisibility(View.GONE);
            editTextPassword.setVisibility(View.GONE);
            buttonLogin.setVisibility(View.GONE);
            buttonRegister.setVisibility(View.GONE);

        } else {
            // Usuario no logueado (Muestra el formulario y oculta el botón de cerrar sesión)
            textViewStatus.setText("Introduce tus credenciales para acceder.");
            buttonLogout.setVisibility(View.GONE);

            // Mostrar formulario de login
            editTextEmail.setVisibility(View.VISIBLE);
            editTextPassword.setVisibility(View.VISIBLE);
            buttonLogin.setVisibility(View.VISIBLE);
            buttonRegister.setVisibility(View.VISIBLE);
        }
    }
}
