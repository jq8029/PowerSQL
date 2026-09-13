package com.jqtools.powersql.db;

import java.util.ArrayList;

import com.jqtools.powersql.constants.Constants;
import com.jqtools.powersql.obj.ColumnInfo;
import com.jqtools.powersql.obj.Info;

public class PostgresData extends DatabaseData {
	@Override
	public String getCatalogAllSQL() {
		return "SELECT distinct CATALOG_NAME as MY_CATALOG FROM information_schema.SCHEMATA order by MY_CATALOG";
	}

	@Override
	public String getSchemaAllSQL(Info info) {
		return "SELECT SCHEMA_NAME FROM information_schema.SCHEMATA order by SCHEMA_NAME";
	}

	@Override
	public String getTableSchemaSQL(Info info) {
		return "SELECT TABLE_NAME from information_schema.tables where TABLE_TYPE <> 'VIEW' and TABLE_SCHEMA = '"
				+ info.getSchema() + "' order by table_name";
	}

	@Override
	public String getViewSchemaSQL(Info info) {
		return "SELECT TABLE_NAME from information_schema.VIEWS where TABLE_SCHEMA = '" + info.getSchema()
				+ "' order by table_name";
	}

	@Override
	public String getColumnSQL(Info info) {
		return "SELECT TABLE_SCHEMA, TABLE_NAME, COLUMN_NAME, DATA_TYPE as TYPE_NAME, ORDINAL_POSITION, IS_NULLABLE, CHARACTER_MAXIMUM_LENGTH as NUM_LENGTH, NUMERIC_PRECISION as MAX_LENGTH, NUMERIC_SCALE as NUM_SCALE, COLUMN_DEFAULT as COL_DEFAULT FROM information_schema.COLUMNS where TABLE_SCHEMA='"
				+ info.getSchema() + "' and TABLE_NAME='" + info.getName() + "' order by ORDINAL_POSITION";
	}

	@Override
	public String getIndexSQL(Info info) {
		return "select * from (SELECT ns.nspname AS table_schema, tbl.relname AS table_name, idx.relname AS index_name, NOT ix.indisunique AS non_unique, CASE WHEN ix.indisprimary THEN 'PRIMARY KEY' WHEN ix.indisunique THEN 'UNIQUE' ELSE 'INDEX' END AS index_type, cols.ordinality AS ordinal_position, att.attname AS column_name FROM pg_catalog.pg_index ix JOIN pg_catalog.pg_class tbl ON tbl.oid = ix.indrelid JOIN pg_catalog.pg_class idx ON idx.oid = ix.indexrelid JOIN pg_catalog.pg_namespace ns ON ns.oid = tbl.relnamespace CROSS JOIN LATERAL unnest(ix.indkey) WITH ORDINALITY AS cols(attnum, ordinality) JOIN pg_catalog.pg_attribute att ON att.attrelid = tbl.oid AND att.attnum = cols.attnum WHERE tbl.relkind = 'r' ORDER BY ns.nspname, tbl.relname, idx.relname, cols.ordinality) where table_schema = '"
				+ info.getSchema() + "' and table_name = '" + info.getName() + "'";
	}

	@Override
	public String getConstraintSQL(Info info) {
		return "SELECT * FROM (SELECT TC.CONSTRAINT_CATALOG AS CATALOG, TC.CONSTRAINT_SCHEMA AS SCHEMA, TC.TABLE_NAME AS TABLE_NAME, TC.CONSTRAINT_NAME AS CONSTRAINT_NAME, TC.CONSTRAINT_TYPE AS CONSTRAINT_TYPE, KCU.COLUMN_NAME AS COLUMN_NAME, KCU.ORDINAL_POSITION AS ORDINAL_POSITION, RC.DELETE_RULE AS DELETE_RULE, RC.UPDATE_RULE AS UPDATE_RULE FROM information_schema.TABLE_CONSTRAINTS AS TC LEFT JOIN information_schema.REFERENTIAL_CONSTRAINTS AS RC ON TC.CONSTRAINT_CATALOG = RC.CONSTRAINT_CATALOG AND TC.CONSTRAINT_SCHEMA = RC.CONSTRAINT_SCHEMA AND TC.CONSTRAINT_NAME = RC.CONSTRAINT_NAME LEFT JOIN information_schema.KEY_COLUMN_USAGE AS KCU ON TC.CONSTRAINT_CATALOG = KCU.CONSTRAINT_CATALOG AND TC.CONSTRAINT_SCHEMA = KCU.CONSTRAINT_SCHEMA AND TC.CONSTRAINT_NAME = KCU.CONSTRAINT_NAME AND TC.TABLE_SCHEMA = KCU.TABLE_SCHEMA AND TC.TABLE_NAME = KCU.TABLE_NAME) AS MTB WHERE CONSTRAINT_TYPE <> 'CHECK' and SCHEMA = '"
				+ info.getSchema() + "'  and TABLE_NAME = '" + info.getName()
				+ "' ORDER BY SCHEMA, TABLE_NAME, CONSTRAINT_NAME";
	}

	@Override
	public String createColumnName(ColumnInfo info) {
		StringBuffer buffer = new StringBuffer().append("ALTER TABLE").append(Constants.LINE_SEPERATOR).append("    ")
				.append(info.getSchema()).append(".").append(info.getName()).append(Constants.LINE_SEPERATOR)
				.append("ADD").append(Constants.LINE_SEPERATOR).append("    ").append(info.getColumnName()).append(" ")
				.append(info.getTypeName());

		if (info.getNumericLen() > 0) {
			buffer.append("(").append(info.getNumericLen());
			if (info.getNumericScale() > 0) {
				buffer.append(",").append(info.getNumericScale());
			}
			buffer.append(")");
		}

		return buffer.toString();
	}

	@Override
	public String renameColumnName(ColumnInfo oldInfo, ColumnInfo newInfo) {
		StringBuffer buffer = new StringBuffer().append("ALTER TABLE ").append("    ").append(oldInfo.getSchema())
				.append(".").append(oldInfo.getName()).append(Constants.LINE_SEPERATOR).append(" CHANGE COLUMN ")
				.append("  ").append(oldInfo.getColumnName()).append(Constants.LINE_SEPERATOR).append("  ")
				.append(newInfo.getColumnName()).append(" ").append(newInfo.getTypeName());

		if (newInfo.getNumericLen() > 0) {
			buffer.append(" ( ").append(newInfo.getNumericLen());

			if (newInfo.getNumericScale() > 0) {
				buffer.append(", ").append(newInfo.getNumericScale());
			}

			buffer.append(" ) ");
		}

		return buffer.toString();
	}

	@Override
	public String dropColumnSQL(ColumnInfo info) {
		return new StringBuffer().append("ALTER TABLE ").append(info.getSchema()).append(".").append(info.getName())
				.append(" DROP COLUMN ").append(info.getColumnName()).toString();
	}

	@Override
	public String changeColumn(ColumnInfo oldInfo, ColumnInfo newInfo) {
		StringBuffer buffer = new StringBuffer().append("ALTER TABLE ").append("    ").append(oldInfo.getSchema())
				.append(".").append(oldInfo.getName()).append(Constants.LINE_SEPERATOR).append(" MODIFY COLUMN ")
				.append("  ").append(oldInfo.getColumnName()).append(" ").append(newInfo.getTypeName());

		if (newInfo.getNumericLen() > 0) {
			buffer.append(" ( ").append(newInfo.getNumericLen());

			if (newInfo.getNumericScale() > 0) {
				buffer.append(", ").append(newInfo.getNumericScale());
			}

			buffer.append(" ) ");
		}

		return buffer.toString();
	}

	@Override
	public ArrayList<String> getAllDataTypes() {
		if (super.getAllDataTypes().size() == 0) {
			String types[] = "bpchar,bigserial,bit,bool,box,bytea,char,cidr,circle,date,float4,float8,name,inet,int8,int2,int4,interval,line,lseg,macaddr,money,numeric,path,point,polygon,serial,text,oid,time,timestamp,timestamptz,timetz,uuid,varchar,xml"
					.split(",");
			for (String str : types) {
				super.getAllDataTypes().add(str.toLowerCase().trim());
			}
		}

		return super.getAllDataTypes();
	}

	@Override
	public ArrayList<String> getDataTypesWithLen() {
		if (super.getDataTypesWithLen().size() == 0) {
			String types[] = "bit,char,numeric,time,timestamp,varchar".split(",");
			for (String str : types) {
				super.getDataTypesWithLen().add(str.toLowerCase().trim());
			}
		}

		return super.getDataTypesWithLen();
	}

	@Override
	public ArrayList<String> getDataTypesWithScale() {
		if (super.getDataTypesWithScale().size() == 0) {
			String types[] = "numeric".split(",");
			for (String str : types) {
				super.getDataTypesWithScale().add(str.toLowerCase().trim());
			}
		}

		return super.getDataTypesWithScale();
	}

	@Override
	public ArrayList<String> getDataTypesWithQuota() {
		if (super.getDataTypesWithQuota().size() == 0) {
			String types[] = "bpchar,char,character,character varying,cidr,date,inet,macaddr,name,text,time,timestamp,timetz,timestamptz,uuid,varchar,xml"
					.split(",");
			for (String str : types) {
				super.getDataTypesWithQuota().add(str.toLowerCase().trim());
			}
		}

		return super.getDataTypesWithQuota();
	}
}
