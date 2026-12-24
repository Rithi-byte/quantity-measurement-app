package com.app.quantitymeasurement.repository;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

// Java writes a header every time an object stream is opened. A second header in the middle of a file
// makes it unreadable, so this stream leaves the header out when adding to an existing file.
class AppendableObjectOutputStream extends ObjectOutputStream {

    AppendableObjectOutputStream(OutputStream out) throws IOException {
        super(out);
    }

    @Override
    protected void writeStreamHeader() throws IOException {
        reset();
    }
}
