package com.example.crudviktorfirebase;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.credentials.ClearCredentialStateRequest;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.ClearCredentialException;
import androidx.credentials.exceptions.GetCredentialException;

import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

import java.util.concurrent.Executors;

public class LogueoGoogleActivity extends AppCompatActivity {

    private Button btnGoogle, btnCerrarSesion;
    private TextView estado;

    private FirebaseAuth mAuth;
    private CredentialManager credentialManager;

    private static final String WEB_CLIENT_ID = "20759906223-iivv38kso73re8itkeavdle1mme5qfd8.apps.googleusercontent.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logueo_google);

        mAuth = FirebaseAuth.getInstance();
        credentialManager = CredentialManager.create(this);

        btnGoogle       = findViewById(R.id.btnGoogle);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        estado = findViewById(R.id.estadoG);

        btnGoogle.setOnClickListener(v -> loginConGoogle());
        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());
    }

    @Override
    protected void onStart() {
        super.onStart();
        actualizarEstado(mAuth.getCurrentUser());
    }

    //  LOGIN CON GOOGLE
    private void loginConGoogle() {

        GetGoogleIdOption googleIdOption = new GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(WEB_CLIENT_ID)
                .build();

        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build();

        credentialManager.getCredentialAsync(
                this,
                request,
                null,
                Executors.newSingleThreadExecutor(),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {

                    @Override
                    public void onResult(GetCredentialResponse result) {
                        // Extraer el token de Google
                        GoogleIdTokenCredential googleCredential =
                                GoogleIdTokenCredential.createFrom(
                                        result.getCredential().getData());

                        String idToken = googleCredential.getIdToken();

                        // Autenticar en Firebase con el token
                        AuthCredential firebaseCredential =
                                GoogleAuthProvider.getCredential(idToken, null);

                        mAuth.signInWithCredential(firebaseCredential)
                                .addOnCompleteListener(LogueoGoogleActivity.this, task -> {
                                    if (task.isSuccessful()) {
                                        runOnUiThread(() -> {
                                            Toast.makeText(LogueoGoogleActivity.this,
                                                    "Login con Google correcto",
                                                    Toast.LENGTH_SHORT).show();
                                            actualizarEstado(mAuth.getCurrentUser());
                                        });
                                    } else {
                                        runOnUiThread(() ->
                                                estado.setText("Error: " +
                                                        task.getException().getMessage()));
                                    }
                                });
                    }

                    @Override
                    public void onError(GetCredentialException e) {
                        runOnUiThread(() ->
                                estado.setText("Error al obtener credencial: " + e.getMessage()));
                    }
                }
        );
    }

    //  CERRAR SESIÓN
    private void cerrarSesion() {
        // Cerrar sesión en Firebase
        mAuth.signOut();

        // Cerrar sesión también en Google (Credential Manager)
        credentialManager.clearCredentialStateAsync(
                new ClearCredentialStateRequest(),
                null,
                Executors.newSingleThreadExecutor(),
                new CredentialManagerCallback<Void, ClearCredentialException>() {
                    @Override
                    public void onResult(Void unused) {
                        runOnUiThread(() -> {
                            actualizarEstado(null);
                            Toast.makeText(LogueoGoogleActivity.this,
                                    "Sesión cerrada", Toast.LENGTH_SHORT).show();
                        });
                    }

                    @Override
                    public void onError(ClearCredentialException e) {
                        runOnUiThread(() ->
                                estado.setText("Error al cerrar sesión: " + e.getMessage()));
                    }
                }
        );
    }


    //  ACTUALIZAR ESTADO
    private void actualizarEstado(FirebaseUser user) {
        if (user != null) {
            estado.setText("Sesión activa: " + user.getEmail());
        } else {
            estado.setText("Sin sesión activa");
        }
    }
}