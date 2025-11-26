package com.example.jobhub_assign;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link create_post#newInstance} factory method to
 * create an instance of this fragment.
 */
public class create_post extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    public create_post() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment create_post.
     */
    // TODO: Rename and change types and number of parameters
    public static create_post newInstance(String param1, String param2) {
        create_post fragment = new create_post();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_create_post, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        EditText ETPostTitle = view.findViewById(R.id.ETPostTitle);
        EditText ETPostContent = view.findViewById(R.id.ETPostContent);
        Button BtnPost=view.findViewById(R.id.BtnPost);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        BtnPost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String postTitle = ETPostTitle.getText().toString();
                String postContent = ETPostContent.getText().toString();

                if(postTitle.isEmpty() || postContent.isEmpty()){
                    Toast.makeText(getActivity(),"Please fill all fields",Toast.LENGTH_SHORT).show();
                    return;
                }else if(postContent.length()>1000){
                    Toast.makeText(getActivity(),"Content cannot exceed 1000 characters",Toast.LENGTH_SHORT).show();
                    return;
                }else if(postTitle.length()>100){
                    Toast.makeText(getActivity(),"Title cannot exceed 100 characters",Toast.LENGTH_SHORT).show();
                    return;
                }

                String userId = "";
                if (mAuth.getCurrentUser() != null) {
                    userId = mAuth.getCurrentUser().getUid();
                } else {
                    Toast.makeText(getContext(), "Please log in to post!", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Prepare forum data
                Map<String, Object> forumData = new HashMap<>();
                forumData.put("forumTitle", postTitle);
                forumData.put("forumContent", postContent);
                forumData.put("userId", userId); // Link to the logged-in user
                forumData.put("postDate", FieldValue.serverTimestamp()); // Automatically set server timestamp

                //Save the post to Firestore
                db.collection("forum").add(forumData)
                        .addOnSuccessListener(documentReference -> {
                            Log.d("Firestore", "Forum post added with ID: " + documentReference.getId());
                            Toast.makeText(getContext(), "Post created successfully!", Toast.LENGTH_SHORT).show();
                            Navigation.findNavController(view).navigate(R.id.action_create_post_to_DestForum);
                        })
                        .addOnFailureListener(e -> {
                            Log.w("Firestore", "Error adding post", e);
                            Toast.makeText(getContext(), "Failed to create post: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }
}