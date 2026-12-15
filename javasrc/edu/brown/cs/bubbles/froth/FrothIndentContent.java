/********************************************************************************/
/*                                                                              */
/*              FrothIndentContent.java                                         */
/*                                                                              */
/*      Handle an indented section                                              */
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

import javax.swing.text.BadLocationException;
import javax.swing.text.Segment;

import edu.brown.cs.bubbles.board.BoardLog;
import edu.brown.cs.bubbles.board.BoardProperties;
import edu.brown.cs.bubbles.bump.BumpClient;


class FrothIndentContent extends FrothSectionContent
{


/********************************************************************************/
/*                                                                              */
/*      Private Storage                                                         */
/*                                                                              */
/********************************************************************************/

private int     tab_size;
private int     indent_size;
private String  indent_string;

private static final int MIN_INDENT = 3;



/********************************************************************************/
/*                                                                              */
/*      Constructors                                                            */
/*                                                                              */
/********************************************************************************/

FrothIndentContent(FrothDocument doc,int sline,int eline)
   throws BadLocationException
{
   super(doc,sline,eline);
   tab_size = 8;
   indent_size = 0;
   indent_string = null;
}


/********************************************************************************/
/*                                                                              */
/*      Spacing methods                                                         */
/*                                                                              */
/********************************************************************************/


private void setupSpacing() throws BadLocationException
{
   BoardProperties balep = BoardProperties.getProperties("Bale");
   // get the tab_size from appropriate property
   String v = balep.getProperty("indent.tabulation.size");
   if (v == null) {
      v = BumpClient.getBump().getOption("org.eclipse.jdt.core.formatter.tabulation.size");
    }
   if (v == null) {
      v = balep.getProperty("Bale.tabsize");
    }
   tab_size = 8;
   try {
      if (v != null) tab_size = Integer.parseInt(v);
    }
   catch (NumberFormatException e) { }
   
   indent_size = 0;
   indent_string = null;
   
   // determine minimum indent
   Segment s = new Segment();
   int minsp = -1;
   int soff = start_offset.getOffset();
   int eoff = end_offset.getOffset();
   try {
      base_document.getText(soff,eoff-soff,s);
    }
   catch (BadLocationException e) {
      BoardLog.logE("FROTH","Problem getting region text " +
            soff + " " + eoff + " " +
            s.length() + " " + base_document.getLength(),e);
      throw e;
    }
      
   int ln = s.length();
   
   boolean sol = true;
   int ind = 0;
   for (int i = 0; i < ln && (minsp < 0 || minsp >= MIN_INDENT); ++i) {
      char c = s.charAt(i);
      if (sol) {
         switch (c) {
            case ' ' :
               ind += 1;
               break;
            case '\t' :
               ind = nextTabPosition(ind);
               break;
            case '\n' :
               ind = 0;
               break;
            default :
               if (minsp < 0 || minsp > ind) minsp = ind;
               sol = false;
               break;
          }
       }
      else if (c == '\n') {
         sol = true;
         ind = 0;
       }
    }
   
   if (minsp <= 0 || minsp < MIN_INDENT) return;
   
   indent_size = minsp;
   indent_string = "";
   for (int i = 0; i < minsp; ++i) indent_string += " ";
}




private int nextTabPosition(int pos)
{
   int npos = (pos + 1 + tab_size);
   int r = npos % tab_size;
   npos -= r;
   
   return npos;
}


/********************************************************************************/
/*                                                                              */
/*      <comment here>                                                          */
/*                                                                              */
/********************************************************************************/


/********************************************************************************/
/*                                                                              */
/*      Line data: information on what needs to be changed per line             */
/*                                                                              */
/********************************************************************************/

private static class LineData {
   
   private int delete_chars;            // initial characters to delete
   private int add_chars;               // spaces to add
   private int line_offset;             // offset of the line
   
   LineData(int offset,int add,int del) {
      line_offset = offset;
      add_chars = add;
      delete_chars = del;
    }
   
   int getOffset()                      { return line_offset; }
   int getAdd()                         { return add_chars; }
   int getDelete()                      { return delete_chars; }
   
   int getViewDelta() {
      if (delete_chars == 0) return 0;
      return add_chars - delete_chars;
    }
   
}       // end of inner class LineData





}       // end of class FrothIndentContent




/* end of FrothIndentContent.java */

