package com.example.jobhub_assign;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link SavedCareerTips#newInstance} factory method to
 * create an instance of this fragment.
 */
public class SavedCareerTips extends Fragment {
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public SavedCareerTips() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment SavedCareerTips.
     */
    // TODO: Rename and change types and number of parameters
    public static SavedCareerTips newInstance(String param1, String param2) {
        SavedCareerTips fragment = new SavedCareerTips();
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

    private VideoAdapter adapter;
    private RecyclerView recyclerView;
    FirebaseFirestore db;
    String userId;
    List<Video>savedTipsList;

    @Override

    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_saved_career_tips, container, false);
        recyclerView = view.findViewById(R.id.recyclerViewSavedTips);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        savedTipsList=new ArrayList<>();
        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        adapter = new VideoAdapter(savedTipsList);
        recyclerView.setAdapter(adapter);
        loadSavedTips();
        return view;
    }

    private void loadSavedTips() {
        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<String> bookmarkedTipsIds = (List<String>) documentSnapshot.get("bookmarkedTips");
                        if (bookmarkedTipsIds != null && !bookmarkedTipsIds.isEmpty()) {
                            loadSavedResourcesFromFirestore();
                        } else {
                            Log.d("Saved_tips", "No bookmarked tips found.");
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e("Saved_tips", "Failed to fetch user data", e));
    }

    private void loadSavedResourcesFromFirestore() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DocumentReference userDoc = db.collection("users").document(userId);

        userDoc.get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<String> bookmarkedTipsIds = (List<String>) documentSnapshot.get("bookmarkedTips");
                        if (bookmarkedTipsIds != null && !bookmarkedTipsIds.isEmpty()) {
                            db.collection("tips")
                                    .whereIn(FieldPath.documentId(), bookmarkedTipsIds)
                                    .get()
                                    .addOnSuccessListener(querySnapshot -> {
                                        savedTipsList.clear();
                                        for (QueryDocumentSnapshot document : querySnapshot) {
                                            Video tips = new Video(
                                                    document.getString("Tips Title"),
                                                    document.getString("TipsURL")
                                            );
                                            tips.setBookmarkedTips(true); // Default
                                            savedTipsList.add(tips);
                                            adapter.notifyDataSetChanged();
                                        }
                                    })
                                    .addOnFailureListener(e -> Log.e("Firestore", "Failed to fetch saved tips", e));
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e("Firestore", "Failed to fetch user document", e));
    }
}