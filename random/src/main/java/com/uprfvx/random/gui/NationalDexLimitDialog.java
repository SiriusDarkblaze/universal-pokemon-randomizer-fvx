package com.uprfvx.random.gui;

import com.uprfvx.random.gamedata.NationalDexDatabase;
import com.uprfvx.romio.gamedata.GenRestrictions;
import com.uprfvx.romio.gamedata.Species;
import com.uprfvx.romio.gamedata.SpeciesSet;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class NationalDexLimitDialog extends JDialog {
    private final Map<Integer, JCheckBox> speciesCheckBoxes = new HashMap<>();
    private boolean pressedOk;
    private final java.util.ResourceBundle bundle =
            java.util.ResourceBundle.getBundle("com/uprfvx/random/gui/Bundle");

    public NationalDexLimitDialog(JFrame parent, List<NationalDexDatabase.Entry> entries, SpeciesSet availableSpecies,
                                  GenRestrictions generationRestrictions, boolean generationLimitEnabled,
                                  Set<Integer> selectedSpecies) {
        super(parent, true);
        setTitle(bundle.getString("NationalDexLimitDialog.title"));
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JLabel note = new JLabel(bundle.getString("NationalDexLimitDialog.generationLimitNote"));
        note.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTabbedPane generations = new JTabbedPane();
        Map<Integer, JPanel> generationLists = new HashMap<>();
        Map<Integer, List<JCheckBox>> checkBoxesByGeneration = new HashMap<>();
        int maxGeneration = entries.stream().mapToInt(NationalDexDatabase.Entry::generation).max().orElse(1);
        for (int generation = 1; generation <= maxGeneration; generation++) {
            JPanel list = new JPanel();
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
            generationLists.put(generation, list);
            checkBoxesByGeneration.put(generation, new ArrayList<>());
            JScrollPane scrollPane = new JScrollPane(list);
            scrollPane.setPreferredSize(new Dimension(320, 360));
            generations.addTab(String.format(bundle.getString("NationalDexLimitDialog.generationTab"), generation),
                    scrollPane);
        }

        Map<Integer, Species> availableByNationalDexId = new HashMap<>();
        for (Species species : availableSpecies) {
            if (species.isBaseForme()) {
                availableByNationalDexId.put(species.getNumber(), species);
            }
        }

        for (NationalDexDatabase.Entry entry : entries) {
            if (!availableByNationalDexId.containsKey(entry.nationalDexId())) {
                continue;
            }
            JCheckBox checkBox = new JCheckBox(String.format("#%03d %s", entry.nationalDexId(), entry.name()));
            checkBox.setToolTipText(String.format(bundle.getString("NationalDexLimitDialog.gameIdTooltip"),
                    entry.gameSpeciesId()));
            checkBox.setSelected(selectedSpecies.contains(entry.nationalDexId()));
            boolean generationAllowed = !generationLimitEnabled || generationRestrictions == null
                    || (entry.generation() <= GenRestrictions.MAX_GENERATION
                    && generationRestrictions.isGenAllowed(entry.generation()));
            checkBox.setEnabled(generationAllowed);
            speciesCheckBoxes.put(entry.nationalDexId(), checkBox);
            checkBoxesByGeneration.get(entry.generation()).add(checkBox);
        }

        for (int generation = 1; generation <= maxGeneration; generation++) {
            JPanel list = generationLists.get(generation);
            List<JCheckBox> checkBoxes = checkBoxesByGeneration.get(generation);
            if (checkBoxes.isEmpty()) {
                list.add(new JLabel(bundle.getString("NationalDexLimitDialog.noEntries")));
            } else {
                for (JCheckBox checkBox : checkBoxes) {
                    list.add(checkBox);
                }
            }
        }

        JButton selectAllButton = new JButton(bundle.getString("NationalDexLimitDialog.selectAll"));
        selectAllButton.addActionListener(event -> speciesCheckBoxes.values().stream()
                .filter(AbstractButton::isEnabled).forEach(checkBox -> checkBox.setSelected(true)));
        JButton clearButton = new JButton(bundle.getString("NationalDexLimitDialog.clear"));
        clearButton.addActionListener(event -> speciesCheckBoxes.values().forEach(checkBox -> checkBox.setSelected(false)));
        JButton okButton = new JButton(bundle.getString("NationalDexLimitDialog.ok"));
        okButton.addActionListener(event -> {
            pressedOk = true;
            setVisible(false);
        });
        JButton cancelButton = new JButton(bundle.getString("NationalDexLimitDialog.cancel"));
        cancelButton.addActionListener(event -> {
            pressedOk = false;
            setVisible(false);
        });

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(selectAllButton);
        controls.add(clearButton);
        controls.add(Box.createHorizontalGlue());
        controls.add(okButton);
        controls.add(cancelButton);

        setLayout(new BorderLayout());
        add(note, BorderLayout.NORTH);
        add(generations, BorderLayout.CENTER);
        add(controls, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }

    public boolean pressedOK() {
        return pressedOk;
    }

    public Set<Integer> getSelectedSpecies() {
        Set<Integer> selected = new TreeSet<>();
        speciesCheckBoxes.forEach((nationalDexId, checkBox) -> {
            if (checkBox.isSelected()) {
                selected.add(nationalDexId);
            }
        });
        return selected;
    }
}
