package com.github.marschall.hibernate.conventions;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.Blob;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.avro.io.DatumReader;
import org.apache.avro.io.DatumWriter;
import org.apache.avro.io.DecoderFactory;
import org.apache.avro.io.EncoderFactory;
import org.apache.avro.specific.SpecificDatumReader;
import org.apache.avro.specific.SpecificDatumWriter;
import org.hibernate.type.SqlTypes;
import org.hibernate.type.descriptor.WrapperOptions;
import org.hibernate.usertype.UserType;
import org.hibernate.usertype.UserTypeCreationContext;

public final class AvroType implements UserType<Object> {
  // see AnnotationBasedUserType,
  
  private final Class<?> returnedClass;
  private final DatumWriter writer;
  private final DatumReader<?> reader;

  public AvroType(UserTypeCreationContext context) {
    this.returnedClass = context.getMemberDetails().getType().asClassType().getClassDetails().toJavaClass();
    this.writer = new SpecificDatumWriter<>(this.returnedClass);
    this.reader = new SpecificDatumReader<>(this.returnedClass);
  }

  @Override
  public int getSqlType() {
    return SqlTypes.BLOB;
  }

  @Override
  public Object nullSafeGet(ResultSet rs, int position, WrapperOptions options) throws SQLException {
    Blob blob = rs.getBlob(position);
    if (rs.wasNull()) {
      return null;
    }
    try {
      if (options.useStreamForLobBinding()) {
        return this.reader.read(null, DecoderFactory.get().directBinaryDecoder(blob.getBinaryStream(), null));
      } else {
        // reminder JDBC is 1 based
        int blobSize = Math.toIntExact(blob.length());
        return this.reader.read(null, DecoderFactory.get().binaryDecoder(blob.getBytes(1L, blobSize), null));
      }
    } catch (IOException e) {
      throw new SQLException("failed to decode Avro object", e);
    } finally {
      blob.free();
    }
  }



  @Override
  public void nullSafeSet(PreparedStatement st, Object value, int position, WrapperOptions options)
      throws SQLException {

    if (value == null) {
      st.setNull(position, SqlTypes.BLOB);
    }
    
    Blob blob = null;
    try {
      if (options.useStreamForLobBinding()) {
        blob = st.getConnection().createBlob();
        // reminder JDBC is 1 based
        try (OutputStream blobStream = blob.setBinaryStream(1L)) {
          this.writer.write(value, EncoderFactory.get().directBinaryEncoder(blobStream, null));
        }
      } else {
        byte[] data;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
          this.writer.write(value, EncoderFactory.get().directBinaryEncoder(bos, null));
          data = bos.toByteArray();
        }
        blob = options.getLobCreator().createBlob(data);
      }
      st.setBlob(position, blob);
    } catch (IOException e) {
      throw new SQLException("failed to encode Avro object", e);
    } finally {
      if (blob != null) {
        blob.free();
      }
    }
  }

  @Override
  public Class<Object> returnedClass() {
    return (Class<Object>) this.returnedClass;
  }

  @Override
  public Object deepCopy(Object value) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isMutable() {
    // TODO Auto-generated method stub
    return true;
  }

}
