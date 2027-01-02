/********************************************************************************/
/*                                                                              */
/*              FrothMDEditor.java                                              */
/*                                                                              */
/*      description of class                                                    */
/*                                                                              */
/********************************************************************************/
/*      Copyright 2011 Brown University -- Steven P. Reiss                    */
/*********************************************************************************
 *  Copyright 2011, Brown University, Providence, RI.                            *
 *                                                                               *
 *                        All Rights Reserved                                    *
 *                                                                               *
 * This program and the accompanying materials are made available under the      *
 * terms of the Eclipse Public License v1.0 which accompanies this distribution, *
 * and is available at                                                           *
 *      http://www.eclipse.org/legal/epl-v10.html                                *
 *                                                                               *
 ********************************************************************************/



package edu.brown.cs.bubbles.froth;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;

import javax.swing.AbstractAction;
import javax.swing.JPanel;
import javax.swing.text.BadLocationException;
import javax.swing.text.PlainDocument;

import org.fife.ui.rsyntaxtextarea.RSyntaxDocument;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rtextarea.RTextScrollPane;

import edu.brown.cs.bubbles.board.BoardFont;
import edu.brown.cs.bubbles.board.BoardLog;
import edu.brown.cs.bubbles.board.BoardProperties;
import edu.brown.cs.bubbles.buda.BudaBubble;
import edu.brown.cs.bubbles.buda.BudaRoot;
import edu.brown.cs.ivy.swing.SwingKey;
import edu.brown.cs.ivy.swing.SwingText;

class FrothMDEditor extends BudaBubble implements FrothConstants
{


/********************************************************************************/
/*                                                                              */
/*      Private Storage                                                         */
/*                                                                              */
/********************************************************************************/

private RSyntaxTextArea text_area;


/********************************************************************************/
/*                                                                              */
/*      Constructors                                                            */
/*                                                                              */
/********************************************************************************/

FrothMDEditor(RSyntaxDocument doc)
{
   text_area = new FrothEditorPane(doc);
   
   text_area.setPreferredSize(new Dimension(300,100));
   int nline = 20;
   int ncol = 64;
   try {
      String cnts = doc.getText(0,doc.getLength());
      String [] lines = cnts.split("\\n");
      nline = lines.length;
      for (String s : lines) {
         ncol = Math.max(ncol,s.length());
       }
    }
   catch (BadLocationException e) { }
   ncol += 10;
   text_area.setColumns(ncol);
   nline += 2;
   nline = Math.min(nline,64);
   text_area.setRows(nline);
   
   Dimension d = text_area.getPreferredSize();
   BoardLog.logD("FROTH","compute preferred size from " + d);
   
   RTextScrollPane scroll = new RTextScrollPane(text_area);
   scroll.setOpaque(false);
   // create a panel in case we want buttons, annotations, etc.
   JPanel main = new JPanel(new BorderLayout());
   Dimension d1 = getPreferredSize();
   BoardLog.logD("FROTH","compute preferred size from " + d1);
   main.add(scroll, BorderLayout.CENTER);
   setContentPane(main,text_area);
}



/********************************************************************************/
/*                                                                              */
/*      Callbacks                                                               */
/*                                                                              */
/********************************************************************************/

@Override public void handleSaveRequest()
{
   // save contents in file if dirty
   // notify FOAM the file has been edited
}


@Override public void handleCommitRequest()
{
   handleSaveRequest();
}


@Override public void handlePopupMenu(MouseEvent e)
{ 
   // display appropriate update from menus
}



/********************************************************************************/
/*                                                                              */
/*      Editor Pane                                                             */
/*                                                                              */
/********************************************************************************/

private class FrothEditorPane extends RSyntaxTextArea {
   
   FrothEditorPane(RSyntaxDocument doc) {
      super(doc);
      
      BoardProperties bp = BoardProperties.getProperties("Froth");
      Font ft = BoardFont.getFont(Font.MONOSPACED,Font.PLAIN,12);
      int tvl = bp.getInt("Froth.tabsize",8);
      getDocument().putProperty(PlainDocument.tabSizeAttribute,tvl);
      
      setFont(bp.getFont("Froth.md.font",ft)); 
      setAnimateBracketMatching(true);
      setClearWhitespaceLinesEnabled(true);
      setCloseCurlyBraces(true);
      setCloseMarkupTags(true);
      setCodeFoldingEnabled(true);
      setMarkOccurrences(true);
      setLineWrap(true);
      setWrapStyleWord(true);
      setTabsEmulated(true);
      setTabSize(tvl);
      
      setOpaque(false);
      
      SwingText.fixKeyBindings(this);
      
      AbstractAction saveallaction = new SaveAction();
      AbstractAction gotodef = new GotoAction(true);
      AbstractAction gotoref = new GotoAction(false);
      SwingKey.registerKeyAction("FROTH",this,saveallaction,"menu S");
      SwingKey.registerKeyAction("FROTH",this,gotodef,"F3");
      SwingKey.registerKeyAction("FROTH",this,gotoref,"F4");
    }
   
}       // end of inner class FrothEditorPane



/********************************************************************************/
/*                                                                              */
/*      Actions                                                                 */
/*                                                                              */
/********************************************************************************/

private class SaveAction extends AbstractAction {
   
   private static final long serialVersionUID = 1;
   
   SaveAction() {
      super("Save All Files");
    }
   
   @Override public void actionPerformed(ActionEvent e) {
      BudaRoot br = BudaRoot.findBudaRoot(FrothMDEditor.this);
      br.handleSaveAllRequest();
    }
   
}       // end of class SaveAction



private class GotoAction extends AbstractAction {
   
   private boolean def_only; 
   
   private static final long serialVersionUID = 1;
   
   GotoAction(boolean def) {
      super("Go to " + (def ? "Definition" : "References"));
      def_only = def;
    }
   
   @Override public void actionPerformed(ActionEvent e) {
      BoardLog.logD("FROTH","LINKS action " + def_only);
      // need to get line number in editor
      // send LINK request to FOAM, get results
      // create a list of BumpLocations
      // create a bubble stack for these
    }
   
}       // end of class GotoAction



}       // end of class FrothMDEditor




/* end of FrothMDEditor.java */

