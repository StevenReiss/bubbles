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
 * Generated in part by AI
 *
 ********************************************************************************/



package edu.brown.cs.bubbles.froth;


import javax.swing.text.BadLocationException;
import javax.swing.text.Position;
import javax.swing.text.Segment;
import javax.swing.undo.CompoundEdit;
import javax.swing.undo.UndoableEdit;


import edu.brown.cs.bubbles.board.BoardProperties;
import edu.brown.cs.bubbles.bump.BumpClient;


class FrothIndentContent extends FrothSectionContent {

/********************************************************************************/
/*                                                                              */
/*      Private storage                                                         */
/*                                                                              */
/********************************************************************************/

private int		        tab_size;

private static final int        MIN_INDENT = 3;



/********************************************************************************/
/*                                                                              */
/*      Constructors                                                            */
/*                                                                              */
/********************************************************************************/

FrothIndentContent(FrothDocument pardoc,int startline,int endline)
   throws BadLocationException
{
   super(pardoc,startline,endline);
   
   // get the tab_size from appropriate property
   BoardProperties balep = BoardProperties.getProperties("Bale");
   String v = balep.getProperty("indent.tabulation.size");
   if (v == null) {
      v = BumpClient.getBump()
         .getOption("org.eclipse.jdt.core.formatter.tabulation.size");
    }
   if (v == null) {
      v = balep.getProperty("Bale.tabsize");
    }
   tab_size = 8;
   try {
      if (v != null) tab_size = Integer.parseInt(v);
    }
   catch (NumberFormatException e) {
    }
}


/********************************************************************************/
/*                                                                              */
/*      Offset methods                                                          */
/*                                                                              */
/********************************************************************************/

int toParentOffset(int subOffset) throws BadLocationException
{
   int rawLen = Math.max(0, end_offset.getOffset() - start_offset.getOffset());
   String rawText = base_content.getString(start_offset.getOffset(), rawLen);
   int k = getActiveIndent();
   
   if (k == 0) {
      return start_offset.getOffset() + Math.min(subOffset, rawLen);
    }
   
   int currentSub = 0;
   int currentRaw = 0;
   String[] lines = rawText.split("\n", -1);
   
   for (String line : lines) {
      String visibleLine = stripColumnsFromLine(line, k);
      int visibleLen = visibleLine.length();
      
      if (subOffset <= currentSub + visibleLen) {
	 int subPosInLine = subOffset - currentSub;
	 LineMapping mapping = mapSubPosInLine(line, k, subPosInLine);
	 return start_offset.getOffset() + currentRaw + mapping.raw_char_offset_in_line;
       }
      
      currentSub += visibleLen + 1;
      currentRaw += line.length() + 1;
    }
   
   return end_offset.getOffset();
}



int toSubOffset(int parentOffset) throws BadLocationException
{
   int clampedParent = Math.max(start_offset.getOffset(),
         Math.min(end_offset.getOffset(), parentOffset));
   int targetRaw = clampedParent - start_offset.getOffset();
   int k = getActiveIndent();
   
   if (k == 0) return targetRaw;
   
   int rawLen = Math.max(0, end_offset.getOffset() - start_offset.getOffset());
   String rawText = base_content.getString(start_offset.getOffset(), rawLen);
   String[] lines = rawText.split("\n", -1);
   
   int currentRaw = 0;
   int currentSub = 0;
   
   for (String line : lines) {
      String visibleLine = stripColumnsFromLine(line, k);
      if (targetRaw <= currentRaw + line.length()) {
	 int rawPosInLine = targetRaw - currentRaw;
	 int rawPrefixChars = line.length() - visibleLine.length();
	 int splitSpaceAdjustment = 0;
	 int col = 0;
	 for (int i = 0; i < line.length() && col < k; i++) {
	    char c = line.charAt(i);
	    if (c == ' ') {
	       col++;
             }
	    else if (c == '\t') {
	       int nextCol = col + (tab_size - (col % tab_size));
	       if (nextCol > k) {
		  splitSpaceAdjustment = nextCol - k;
		  rawPrefixChars = i + 1;
                }
	       col = nextCol;
             }
	    else {
	       break;
             }
          }
	 int visiblePos = Math.max(0, rawPosInLine - rawPrefixChars) +
                                          (rawPosInLine >= rawPrefixChars ? splitSpaceAdjustment : 0);
	 return currentSub + Math.min(visibleLine.length(), visiblePos);
       }
      currentRaw += line.length() + 1;
      currentSub += visibleLine.length() + 1;
    }
   
   return currentSub;
}


/********************************************************************************/
/*                                                                              */
/*      Compute the visual column width on a single line                        */
/*                                                                              */
/********************************************************************************/

private int measureVisualIndent(String line)
{
   int col = 0;
   for (int i = 0; i < line.length(); i++) {
      char c = line.charAt(i);
      if (c == ' ') {
	 col += 1;
       }
      else if (c == '\t') {
	 col += tab_size - (col % tab_size);
       }
      else {
	 break;
       }
    }
   return col;
}


/********************************************************************************/
/*                                                                              */
/*      Compute the visual column width across all non-empty lines              */
/*                                                                              */
/********************************************************************************/

public int getActiveIndent()
{
   try {
      int rawLen = Math.max(0, end_offset.getOffset() - start_offset.getOffset());
      if (rawLen == 0) return 0;
      
      String rawText = base_content.getString(start_offset.getOffset(), rawLen);
      String[] lines = rawText.split("\n", -1);
      
      int minIndent = Integer.MAX_VALUE;
      boolean hasNonEmptyLine = false;
      
      for (String line : lines) {
	 if (line.isEmpty()) continue;
	 hasNonEmptyLine = true;
	 minIndent = Math.min(minIndent, measureVisualIndent(line));
       }
      
      if (!hasNonEmptyLine || minIndent < MIN_INDENT) {
	 return 0;
       }
      return minIndent;
    }
   catch (BadLocationException e) {
      return 0;
    }
}



/********************************************************************************/
/*                                                                              */
/*      Build the virtual text -- what the document sees                        */
/*                                                                              */
/********************************************************************************/

private String buildVirtualText() throws BadLocationException
{
   int rawLen = Math.max(0, end_offset.getOffset() - start_offset.getOffset());
   if (rawLen == 0) return "\n";
   
   String rawText = base_content.getString(start_offset.getOffset(), rawLen);
   int k = getActiveIndent();
   
   String[] lines = rawText.split("\n", -1);
   StringBuilder sb = new StringBuilder(rawText.length() + 1);
   for (int i = 0; i < lines.length; i++) {
      sb.append(stripColumnsFromLine(lines[i], k));
      if (i < lines.length - 1) {
	 sb.append('\n');
       }
    }
   sb.append('\n');
   return sb.toString();
}



private String stripColumnsFromLine(String line,int k)
{
   if (k <= 0 || line.isEmpty()) return line;
   
   int col = 0;
   int idx = 0;
   while (idx < line.length() && col < k) {
      char c = line.charAt(idx);
      if (c == ' ') {
	 col += 1;
	 idx++;
       }
      else if (c == '\t') {
	 int nextCol = col + (tab_size - (col % tab_size));
	 if (nextCol <= k) {
	    col = nextCol;
	    idx++;
          }
	 else {
	    int leftoverSpaces = nextCol - k;
	    return " ".repeat(leftoverSpaces) + line.substring(idx + 1);
          }
       }
      else {
	 break;
       }
    }
   
   return line.substring(idx);
}


/********************************************************************************/
/*                                                                              */
/*      Content methods                                                         */
/*                                                                              */
/********************************************************************************/

@Override public Position createPosition(int offset) throws BadLocationException
{
   if (offset < 0 || offset > length()) {
      throw new BadLocationException("Invalid position offset",offset);
    }
   final Position parentPos = base_content.createPosition(toParentOffset(offset));
   return () -> {
      try {
	 return toSubOffset(parentPos.getOffset());
       }
      catch (BadLocationException e) {
	 return 0;
       }
    };
}



@Override public int length()
{
   try {
      return buildVirtualText().length();
    }
   catch (BadLocationException e) {
      return 1;
    }
}



@Override public UndoableEdit insertString(int where,String str) 
   throws BadLocationException
{
   if (where < 0 || where >= length()) {
      throw new BadLocationException("Invalid insert offset",where);
    }
   int k = getActiveIndent();
   int rawLen = Math.max(0, end_offset.getOffset() - start_offset.getOffset());
   String rawText = base_content.getString(start_offset.getOffset(), rawLen);
   CompoundEdit compoundEdit = new CompoundEdit();
   boolean expandedTab = false;
   int currentSub = 0;
   int currentRaw = 0;
   for (String line : rawText.split("\n", -1)) {
      String visibleLine = stripColumnsFromLine(line, k);
      if (where <= currentSub + visibleLine.length()) {
	 LineMapping mapping = mapSubPosInLine(line, k, where - currentSub);
	 if (mapping.inside_split_tab) {
	    int tabParentOffset = start_offset.getOffset() + currentRaw +
               mapping.split_tab_index_in_line;
	    UndoableEdit removeTab = base_content.remove(tabParentOffset, 1);
	    if (removeTab != null) compoundEdit.addEdit(removeTab);
	    UndoableEdit insertSpaces = base_content.insertString(tabParentOffset,
                  " ".repeat(mapping.split_tab_total_width));
	    if (insertSpaces != null) compoundEdit.addEdit(insertSpaces);
	    expandedTab = true;
          }
	 break;
       }
      currentSub += visibleLine.length() + 1;
      currentRaw += line.length() + 1;
    }
   int parentWhere = toParentOffset(where);
   String textToInsert = str;
   if (k > 0 && str.contains("\n")) {
      textToInsert = str.replace("\n", "\n" + " ".repeat(k));
    }
   UndoableEdit mainInsert = base_content.insertString(parentWhere, textToInsert);
   if (!expandedTab) {
      return mainInsert;
    }
   if (mainInsert != null) compoundEdit.addEdit(mainInsert);
   compoundEdit.end();
   return compoundEdit;
}


@Override public UndoableEdit remove(int where,int nitems) 
   throws BadLocationException
{
   if (where < 0 || nitems < 0 || where + nitems >= length()) {
      throw new BadLocationException("Invalid remove range",where);
    }
   if (nitems == 0) return null;
   int parentStart = toParentOffset(where);
   int parentEnd = toParentOffset(where + nitems);
   return base_content.remove(parentStart, parentEnd - parentStart);
}



@Override public String getString(int where,int len)
   throws BadLocationException
{
   String virtual = buildVirtualText();
   if (where < 0 || len < 0 || where + len > virtual.length()) {
      throw new BadLocationException("Invalid getString range",where);
    }
   return virtual.substring(where, where + len);
}

@Override public void getChars(int where,int len,Segment txt)
   throws BadLocationException
{
   String str = getString(where, len);
   txt.array = str.toCharArray();
   txt.offset = 0;
   txt.count = str.length();
}


@Override public char charAt(int where) throws BadLocationException
{
   String str = getString(where, 1);
   return str.charAt(0);
}


/********************************************************************************/
/*                                                                              */
/*      Compute line mappings                                                   */
/*                                                                              */
/********************************************************************************/

private LineMapping mapSubPosInLine(String rawLine,int k,int subPosInLine)
{
   if (k <= 0) {
      return new LineMapping(Math.min(subPosInLine, rawLine.length()));
    }
   
   int col = 0;
   int idx = 0;
   while (idx < rawLine.length() && col < k) {
      char c = rawLine.charAt(idx);
      if (c == ' ') {
	 col += 1;
	 idx++;
       }
      else if (c == '\t') {
	 int tabWidth = tab_size - (col % tab_size);
	 int nextCol = col + tabWidth;
	 if (nextCol <= k) {
	    col = nextCol;
	    idx++;
          }
	 else {
	    int leftoverSpaces = nextCol - k;
	    if (subPosInLine < leftoverSpaces) {
	       return new LineMapping(idx,true,idx,tabWidth);
             }
	    return new LineMapping(idx + 1 + (subPosInLine - leftoverSpaces));
          }
       }
      else {
	 break;
       }
    }
   return new LineMapping(Math.min(rawLine.length(), idx + subPosInLine));
}



private static class LineMapping {
   private final int     raw_char_offset_in_line;
   private final boolean inside_split_tab;
   private final int     split_tab_index_in_line;
   private final int     split_tab_total_width;
   
   LineMapping(int rawCharOffsetInLine) {
      this(rawCharOffsetInLine,false,-1,0);
    }
   
   LineMapping(int rawCharOffsetInLine,boolean insideSplitTab,int splitTabIndexInLine,
         int splitTabTotalWidth) {
      this.raw_char_offset_in_line = rawCharOffsetInLine;
      this.inside_split_tab = insideSplitTab;
      this.split_tab_index_in_line = splitTabIndexInLine;
      this.split_tab_total_width = splitTabTotalWidth;
    }
   
}       // end of inner class LineMapping



} // end of class FrothIndentContent




/* end of FrothIndentContent.java */

