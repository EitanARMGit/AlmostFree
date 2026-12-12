package com.example.almostfree.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.almostfree.R;

import java.util.ArrayList;

public class TabTwoFragment extends Fragment {

    private ListView tipsListView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tab_two, container, false);

        tipsListView = view.findViewById(R.id.tipsListView);

        ArrayList<String> tipsTitles = new ArrayList<>();
        tipsTitles.add("1. פגישה במקום ציבורי ומואר");
        tipsTitles.add("2. בדיקת המוצר לפני התשלום");
        tipsTitles.add("3. שימוש בצ'אט של האפליקציה");
        tipsTitles.add("4. צילום ברור ותיאור מדויק");
        tipsTitles.add("5. זהירות מהעברות כסף מראש");

        ArrayList<String> tipsDetails = new ArrayList<>();
        tipsDetails.add("מומלץ תמיד לתאם מסירה במקומות ציבוריים, מוארים והומי אדם (כגון קניון או מרכז מסחרי) ולא במקומות מבודדים.");
        tipsDetails.add("לפני שמשלמים, ודאו שהמוצר תקין, תואם לתמונות ולתיאור, ובדקו את תקינותו בפועל.");
        tipsDetails.add("שמרו על כל התקשורת בתוך הצ'אט המאובטח של AlmostFree כדי שיהיה תיעוד מסודר של הסיכום מול המוכר או הקונה.");
        tipsDetails.add("אם אתם מפרסמים מוצר, העלו תמונה ברורה באור טוב ופרטו את מצבו האמיתי (חדש, כמו חדש או משומש) כדי למנוע אי הבנות.");
        tipsDetails.add("אל תעבירו תשלום מראש לפני שראיתם את המוצר בעיניים ווידאתם שהוא בידיכם.");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_list_item_1,
                tipsTitles
        );
        tipsListView.setAdapter(adapter);

        tipsListView.setOnItemClickListener((parent, itemView, position, id) -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle(tipsTitles.get(position))
                    .setMessage(tipsDetails.get(position))
                    .setPositiveButton("הבנתי", null)
                    .show();
        });

        return view;
    }
}
