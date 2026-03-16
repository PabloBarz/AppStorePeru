package com.example.appstoreperu;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.appstoreperu.network.ApiConfig;

import org.json.JSONException;
import org.json.JSONObject;

public class RegistrarMarcas extends AppCompatActivity {

    private EditText edtMarcaR;
    private Button btnRegistrarMarca;
    private RequestQueue requestQueue;

    private String marca;

    private void loadUI() {
        edtMarcaR = findViewById(R.id.edtMarcaR);
        btnRegistrarMarca = findViewById(R.id.btnRegistrarMarca);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registrar_marcas);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            //v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        loadUI();

        requestQueue = Volley.newRequestQueue(this);

        btnRegistrarMarca.setOnClickListener(v -> validarMarca());
    }

    private void validarMarca() {

        if (edtMarcaR.getText().toString().trim().isEmpty()) {
            edtMarcaR.setError("Ingrese la marca");
            edtMarcaR.requestFocus();
            return;
        }

        marca = edtMarcaR.getText().toString().trim();

        if(marca.length() < 2){
            edtMarcaR.setError("Minimo 2 caracteres");
            edtMarcaR.requestFocus();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Marcas");
        builder.setMessage("¿Seguro desea registrar la marca?");

        builder.setPositiveButton("Sí", (dialog, which) -> registrarMarca());
        builder.setNegativeButton("No", null);

        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    private void registrarMarca() {
        JSONObject jsonObject = new JSONObject();

        try {
            jsonObject.put("marca", marca);
        } catch (JSONException e) {
            Log.e("ErrorJSON", e.toString());
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST,
                ApiConfig.URL_MARCAS,
                jsonObject,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            String mensaje = response.getString("message");
                            Toast.makeText(getApplicationContext(), mensaje, Toast.LENGTH_SHORT).show();
                            resetUI();
                        } catch (JSONException e) {
                            Log.e("ErrorJSON", e.toString());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        NetworkResponse response = volleyError.networkResponse;

                        if (response != null && response.data != null) {
                            int statusCode = response.statusCode;
                            String errorJson = new String(response.data);

                            Log.e("VolleyError", "Código: " + statusCode);
                            Log.e("VolleyError", "Respuesta: " + errorJson);
                        } else {
                            Log.e("VolleyError", "Sin respuesta del servidor");
                        }

                        Toast.makeText(getApplicationContext(), "Error al registrar marca", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        requestQueue.add(jsonObjectRequest);
    }

    private void resetUI() {
        edtMarcaR.setText("");
        edtMarcaR.requestFocus();
    }

}