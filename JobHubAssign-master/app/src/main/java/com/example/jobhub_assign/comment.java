package com.example.jobhub_assign;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link comment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class comment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private Button BtnSendComment;
    private EditText ETComment;
    private RecyclerView RVComment;
    private RecyclerView.Adapter adapter;

    public comment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment comment.
     */
    // TODO: Rename and change types and number of parameters
    public static comment newInstance(String param1, String param2) {
        comment fragment = new comment();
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
        return inflater.inflate(R.layout.fragment_comment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);

        // Initialize Firebase instances
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        String postId = getArguments() != null ? getArguments().getString("postId") : null;
        if (postId == null) {
            Toast.makeText(getContext(), "Error: postId not found", Toast.LENGTH_SHORT).show();
            return;
        }
        RVComment = view.findViewById(R.id.RVComment);
        RVComment.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new CommentViewAdapter(new ArrayList<>(), getContext());
        RVComment.setAdapter(adapter);

        ETComment = view.findViewById(R.id.ETComment);
        BtnSendComment = view.findViewById(R.id.BtnSendComment);

        loadComments(postId);

        BtnSendComment.setOnClickListener(v -> {
            String commentContent = ETComment.getText().toString().trim();

            if (!commentContent.isEmpty()) {
                Log.d("CommentActivity", "Sending comment, postId: " + postId); // Log to confirm it's called
                CollectionReference commentsRef = db.collection("forum").document(postId).collection("comments");

                String currentUserUid = mAuth.getCurrentUser().getUid();

                // Fetch the username asynchronously
                db.collection("users").document(currentUserUid).get().addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String userName = documentSnapshot.getString("userName");

                        // Create comment data with the actual username
                        Map<String, Object> comment = new HashMap<>();
                        comment.put("commentContent", commentContent);
                        comment.put("commentUser", userName); // Use the actual user name here
                        comment.put("commentDate", FieldValue.serverTimestamp());

                        // Add the comment to Firestore
                        commentsRef.add(comment).addOnSuccessListener(docRef -> {
                            Toast.makeText(getContext(), "Comment added!", Toast.LENGTH_SHORT).show();
                            ETComment.setText(""); // Clear input
                            loadComments(postId); // Refresh comments after adding the comment

                            // Increment the commentsCount field
                            db.collection("forum").document(postId)
                                    .update("commentsCount", FieldValue.increment(1)) // Increment Firestore field
                                    .addOnSuccessListener(aVoid -> Log.d("Firestore", "commentsCount incremented for postId: " + postId))
                                    .addOnFailureListener(e -> Log.e("Firestore", "Error incrementing commentsCount for postId: " + postId, e));
                        }).addOnFailureListener(e -> {
                            Toast.makeText(getContext(), "Error adding comment", Toast.LENGTH_SHORT).show();
                        });
                    } else {
                        Toast.makeText(getContext(), "User not found", Toast.LENGTH_SHORT).show();
                    }
                }).addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error fetching user info", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void loadComments(String postId) {
        CollectionReference commentsRef = db.collection("forum").document(postId).collection("comments");

        commentsRef.orderBy("commentDate", com.google.firebase.firestore.Query.Direction.ASCENDING).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Log.d("Firestore", "Comment documents fetched successfully");
                List<StoreComment> commentList = new ArrayList<>();
                Log.d("Firestore", "Total comments fetched: " + commentList.size());

                for (QueryDocumentSnapshot doc : task.getResult()) {
                    String commentId = doc.getId();
                    String content = doc.getString("commentContent");
                    String user = doc.getString("commentUser");

                    // Get postDate as Timestamp and format it as a string
                    Timestamp postDateTimestamp = doc.getTimestamp("commentDate");
                    String commentDate;
                    if (postDateTimestamp != null) {
                        Date date = postDateTimestamp.toDate();
                        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
                        commentDate = dateFormat.format(date); // Format the date to string
                    } else {
                        commentDate = "No Date";
                    }

                    // Log each comment data
                    Log.d("Firestore", "Comment fetched: ID=" + commentId + ", Content=" + content + ", User=" + user + ", Date=" + commentDate);

                    commentList.add(new StoreComment(commentId, content, user, commentDate));
                }
                // Log the result to check if data is fetched
                Log.d("Firestore", "Fetched comments: " + commentList);

                // Update the RecyclerView adapter with the new comment list
                ((CommentViewAdapter) adapter).updateComments(commentList); // Update adapter method (you may need to create it)

                // Update commentsCount in the forum document
                db.collection("forum").document(postId)
                        .update("commentsCount", commentList.size()) // Update Firestore with the new count
                        .addOnSuccessListener(aVoid -> Log.d("Firestore", "commentsCount updated for postId: " + postId))
                        .addOnFailureListener(e -> Log.e("Firestore", "Error updating commentsCount for postId: " + postId, e));
            }else{
                Log.w("Firestore", "Error getting documents.", task.getException());
            }
        });
    }
}
