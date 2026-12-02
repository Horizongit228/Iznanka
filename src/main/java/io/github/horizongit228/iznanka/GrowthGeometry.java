package io.github.horizongit228.iznanka;

import com.google.gson.JsonParser;
import net.minecraft.block.Block;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;

final class GrowthGeometry {
    private GrowthGeometry(){}
    static EnumMap<Direction,VoxelShape> create(String id){
        var boxes=new ArrayList<double[]>();
        // Read our own packaged model on both client and dedicated server, without client classes.
        try(var stream=GrowthGeometry.class.getResourceAsStream("/assets/iznanka/models/block/"+id+".json")){
            if(stream==null)throw new IllegalStateException("Missing model "+id);
            var model=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
            for(var element:model.getAsJsonArray("elements")){
                var e=element.getAsJsonObject();
                var a=e.getAsJsonArray("from");var b=e.getAsJsonArray("to");
                boxes.add(new double[]{a.get(0).getAsDouble(),a.get(1).getAsDouble(),a.get(2).getAsDouble(),b.get(0).getAsDouble(),b.get(1).getAsDouble(),b.get(2).getAsDouble()});
            }
            if(boxes.isEmpty())throw new IllegalStateException("Empty geometry "+id);
        }catch(java.io.IOException e){throw new IllegalStateException("Cannot read geometry "+id,e);}
        var shapes=new EnumMap<Direction,VoxelShape>(Direction.class);
        for(Direction d:Direction.values()){
            VoxelShape result=VoxelShapes.empty();
            for(double[] b:boxes){
                double x=b[0],y=b[1],z=b[2],X=b[3],Y=b[4],Z=b[5];
                VoxelShape part=switch(d){
                    case UP -> Block.createCuboidShape(x,y,z,X,Y,Z);
                    case DOWN -> Block.createCuboidShape(x,16-Y,16-Z,X,16-y,16-z);
                    case NORTH -> Block.createCuboidShape(x,z,16-Y,X,Z,16-y);
                    case EAST -> Block.createCuboidShape(y,z,16-X,Y,Z,16-x);
                    case SOUTH -> Block.createCuboidShape(16-X,z,y,16-x,Z,Y);
                    case WEST -> Block.createCuboidShape(16-Y,z,x,16-y,Z,X);
                };
                result=VoxelShapes.union(result,part);
            }
            shapes.put(d,result.simplify());
        }
        return shapes;
    }
}
