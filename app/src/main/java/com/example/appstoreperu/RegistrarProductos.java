package com.example.appstoreperu;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.widget.Adapter;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Network;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.appstoreperu.entidades.Marcas;
import com.example.appstoreperu.network.ApiConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class RegistrarProductos extends AppCompatActivity {

    private Spinner spnMarcas;
    private EditText edtDescripcionR, edtPrecioR, edtStockR, edtGarantiaR;
    private Button btnRegistrarProducto;
    private RequestQueue requestQueue;

    ArrayList<Marcas> listaMarcas;

    private int idmarca, stock,garantia;
    private String descripcion;
    private double precio;

    private void loadUI() {
        spnMarcas = findViewById(R.id.spnMarcas);
        edtDescripcionR = findViewById(R.id.edtDescripcionR);
        edtPrecioR = findViewById(R.id.edtPrecioR);
        edtStockR = findViewById(R.id.edtStockR);
        edtGarantiaR = findViewById(R.id.edtGarantiaR);
        btnRegistrarProducto = findViewById(R.id.btnRegistrarProducto);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registrar_productos);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        listaMarcas = new ArrayList<>();

        loadUI();

        requestQueue = Volley.newRequestQueue(this);
        cargarMarcas();
        btnRegistrarProducto.setOnClickListener(v -> validarProductos());
    }

    private void cargarMarcas(){
        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET,
                ApiConfig.URL_MARCAS,
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray jsonArray) {

                        listaMarcas.add(new Marcas(0, "Seleccione una marca"));

                       try {
                           for(int i = 0; i<jsonArray.length();i++ ){

                               JSONObject jsonObject = jsonArray.getJSONObject(i);
                               int id = jsonObject.getInt("id");
                               String marca = jsonObject.getString("marca");

                               Marcas marcas = new Marcas(id,marca);
                               listaMarcas.add(marcas);

                           }

                           ArrayAdapter<Marcas> adapter = new ArrayAdapter<>(getApplicationContext(), android.R.layout.simple_spinner_item,listaMarcas);
                           adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

                           spnMarcas.setAdapter(adapter);
                       }catch (JSONException e){
                           Log.e("ErrorJSON", e.toString());
                           Toast.makeText(getApplicationContext(), "Error al procesar marcas", Toast.LENGTH_SHORT).show();
                       }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Log.e("VolleyError", volleyError.toString());
                        Toast.makeText(getApplicationContext(), "No se pudieron cargar las marcas", Toast.LENGTH_SHORT).show();
                    }
                }

        );

        requestQueue.add(jsonArrayRequest);
    }

    @SuppressLint("DefaultLocale")
    private void validarProductos() {
        Marcas marcaSeleccionada = (Marcas) spnMarcas.getSelectedItem();

        if (marcaSeleccionada.getId() == 0) {
            Toast.makeText(this, "Seleccione una marca", Toast.LENGTH_SHORT).show();
            return;
        }

        if (edtDescripcionR.getText().toString().trim().isEmpty()) {
            edtDescripcionR.setError("Ingrese la descripción");
            edtDescripcionR.requestFocus();
            return;
        }

        if (edtPrecioR.getText().toString().trim().isEmpty()) {
            edtPrecioR.setError("Ingrese el precio");
            edtPrecioR.requestFocus();
            return;
        }

        if (edtStockR.getText().toString().trim().isEmpty()) {
            edtStockR.setError("Ingrese el stock");
            edtStockR.requestFocus();
            return;
        }

        if (edtGarantiaR.getText().toString().trim().isEmpty()) {
            edtGarantiaR.setError("Ingrese la garantía");
            edtGarantiaR.requestFocus();
            return;
        }

        descripcion = edtDescripcionR.getText().toString().trim();
        idmarca = marcaSeleccionada.getId();

        try {
            precio = Double.parseDouble(edtPrecioR.getText().toString().trim());

            if (precio <= 0) {
                edtPrecioR.setError("Ingrese un precio válido");
                edtPrecioR.requestFocus();
                return;
            }

            if (precio > 99999.99) {
                edtPrecioR.setError("El precio máximo es 99999.99");
                edtPrecioR.requestFocus();
                return;
            }


        } catch (NumberFormatException e) {
            edtPrecioR.setError("Formato incorrecto");
            edtPrecioR.requestFocus();
            return;
        }

        try {
            stock = Integer.parseInt(edtStockR.getText().toString().trim());
            if (stock < 0) {
                edtStockR.setError("El stock no puede ser negativo");
                edtStockR.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            edtStockR.setError("Ingrese un número válido");
            edtStockR.requestFocus();
            return;
        }

        try {
            garantia = Integer.parseInt(edtGarantiaR.getText().toString().trim());
            if (garantia < 0 || garantia > 36) {
                edtGarantiaR.setError("La garantía debe estar entre 0 y 36");
                edtGarantiaR.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            edtGarantiaR.setError("Ingrese un número válido");
            edtGarantiaR.requestFocus();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Productos");
        builder.setMessage("¿Seguro desea registrar el producto?");

        builder.setPositiveButton("Si", (dialog, which) -> registrarProducto());
        builder.setNegativeButton("No", null);

        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    private void registrarProducto(){
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("idmarca", idmarca);
            jsonObject.put("descripcion", descripcion);
            jsonObject.put("precio", precio);
            jsonObject.put("stock", stock);
            jsonObject.put("garantia", garantia);
        } catch (JSONException e) {
            Log.e("ErrorJSON", e.toString());
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST,
                ApiConfig.URL_PRODUCTOS,
                jsonObject,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        try {
                            String mensaje = jsonObject.getString("message");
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

                        if(response != null && response.data != null){
                            int statusCode = response.statusCode;
                            String errorJson = new String(response.data);
                            Log.e("VolleyError", "Código: " + statusCode);
                            Log.e("VolleyError", "Respuesta: " + errorJson);
                        } else {
                            Log.e("VolleyError", "Sin respuesta del servidor");
                        }

                        Toast.makeText(getApplicationContext(), "Error al registrar producto", Toast.LENGTH_SHORT).show();

                    }
                }
        );

        requestQueue.add(jsonObjectRequest);
    }

    private void resetUI(){
        edtDescripcionR.setText("");
        edtPrecioR.setText("");
        edtStockR.setText("");
        edtGarantiaR.setText("");
        spnMarcas.setSelection(0);

    }
}