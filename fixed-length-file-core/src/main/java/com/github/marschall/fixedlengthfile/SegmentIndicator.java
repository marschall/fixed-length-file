package com.github.marschall.fixedlengthfile;

public enum SegmentIndicator {

  PRESENT {
    @Override
    char getValue() {
      return PRESENT_VALUE;
    }
  },
  ABSENT {
    @Override
    char getValue() {
      return ABSENT_VALUE;
    }
  },
  SPACES {
    @Override
    char getValue() {
      return SPACES_VALUE;
    }
  };

  static final char PRESENT_VALUE = 'Y';
  static final char ABSENT_VALUE = 'N';
  static final char SPACES_VALUE = 'S';

  abstract char getValue();
  
  static SegmentIndicator fromChar(char c) {
    return switch (c) {
      case SegmentIndicator.PRESENT_VALUE -> SegmentIndicator.PRESENT;
      case SegmentIndicator.SPACES_VALUE -> SegmentIndicator.SPACES;
      case SegmentIndicator.ABSENT_VALUE -> SegmentIndicator.ABSENT;
      default -> throw new FileFormatException("Unexpected segment indicator: " + c);
    };
  }

}
