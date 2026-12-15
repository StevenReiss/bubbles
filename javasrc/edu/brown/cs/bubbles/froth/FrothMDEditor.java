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

import javax.swing.JPanel;
import javax.swing.text.PlainDocument;

import org.fife.ui.rsyntaxtextarea.RSyntaxDocument;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rtextarea.RTextScrollPane;

import edu.brown.cs.bubbles.board.BoardFont;
import edu.brown.cs.bubbles.board.BoardLog;
import edu.brown.cs.bubbles.board.BoardProperties;
import edu.brown.cs.bubbles.buda.BudaBubble;

class FrothMDEditor extends RSyntaxTextArea implements FrothConstants
{


/********************************************************************************/
/*                                                                              */
/*      Private Storage                                                         */
/*                                                                              */
/********************************************************************************/



/********************************************************************************/
/*                                                                              */
/*      Constructors                                                            */
/*                                                                              */
/********************************************************************************/

FrothMDEditor(RSyntaxDocument doc)
{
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
   
   // add local actions for GOTO def/GOTO ref/...
}


/********************************************************************************/
/*                                                                              */
/*      Create a bubble for this editor                                         */
/*                                                                              */
/********************************************************************************/

BudaBubble createBubble()
{
   return new FrothBubble();
}


private class FrothBubble extends BudaBubble {
   
   FrothBubble() {
      RTextScrollPane scroll = new RTextScrollPane(this);
      scroll.setOpaque(false);
      JPanel main = new JPanel(new BorderLayout());
      Dimension d = getPreferredSize();
      BoardLog.logD("FROTH","compute preferred size from " + d);
      main.add(scroll, BorderLayout.CENTER);
      setContentPane(main,FrothMDEditor.this);
    }
   
}

}       // end of class FrothMDEditor




/* end of FrothMDEditor.java */

